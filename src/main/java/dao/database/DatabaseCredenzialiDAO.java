package dao.database;

import dao.interfacce.CredenzialiDAO;
import dao.interfacce.database.DatabaseCredenzialiDAOPersistence;
import model.Credenziali;
import model.Ruolo;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class DatabaseCredenzialiDAO extends DatabaseAbstractDAO implements CredenzialiDAO, DatabaseCredenzialiDAOPersistence {

    // Cache delle credenziali deserializzate, indicizzate per username
    private final Map<String, Credenziali> cache = new HashMap<>();

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    //metodo che restituisce un oggetto Credenziali, dato un nomeUtente
    @Override
    public Credenziali findByUsername(String nomeUtente) {

        // Verifica se le credenziali con password valorizzata sono già presenti in memoria
        Credenziali credenziali = cache.get(nomeUtente);
        if (credenziali != null && !credenziali.isPasswordHidden()) {
            return credenziali;
        }

        String sql = "{CALL CercaCredenziali(?)}";

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, nomeUtente);

            //esegue la query
            //try-with-resources: al termine del blocco try, invoca la chiusura di resultSet
            try (ResultSet resultSet = statement.executeQuery()) {

                //se il resultSet contiene un elemento, restituisci un nuovo oggetto Credenziali
                if (resultSet.next()) {
                    credenziali = new Credenziali(
                            resultSet.getString("NomeUtente"),
                            resultSet.getString("Password"),
                            Ruolo.valueOf(resultSet.getString("Ruolo"))
                    );

                    // Inserisce in cache le credenziali deserializzate
                    cache.put(nomeUtente, credenziali);
                    return credenziali;
                }

                //altrimenti, restituisci null
                return null;
            }
        }catch (SQLException ex){
            throw handleSQLException("Errore durante il recupero delle credenziali.", ex);
        }
    }


    //metodo che verifica l'esistenza di un'entity serializzata con un determinato username
    @Override
    public boolean existsByUsername(String username) {

        // Verifica se esistono credenziali già caricate in memoria con username che corrisponde a quello ricercato
        Credenziali credenziali = cache.get(username);
        if (credenziali != null) {
            return true;
        }

        String query = "{CALL VerificaEsistenzaUsername(?, ?)}";

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
             CallableStatement statement = connection.prepareCall(query)) {

            statement.setString(1, username);
            statement.registerOutParameter(2, Types.BOOLEAN);

            //esegue la query (viene ritornato un booleano invece che un ResultSet)
            statement.execute();

            //ritorna TRUE se esiste entity serializzata con username specificato, FALSE altrimenti
            return statement.getBoolean(2);
        } catch (SQLException ex) {
            throw handleSQLException("Impossibile verificare la disponibilità dello username.", ex);
        }
    }


    /** Metodo che serializza un oggetto Credenziali utilizzando una connessione esistente.
     * La connessione è gestita dal DAO chiamante.
     */
    @Override
    public void registra(Credenziali credenziali, Connection connection) throws SQLException {

        String sql = "{CALL RegistraCredenziali(?, ?, ?)}";

        if (credenziali.isPasswordHidden()) {
            throw new IllegalArgumentException(
                    "Le credenziali utilizzate possiedono PASSWORD_HIDDEN."
            );
        }

        //prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement
        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, credenziali.getUsername());
            statement.setString(2, credenziali.getPassword());
            statement.setString(3, credenziali.getRuolo().name());

            statement.execute();
        }
    }


    /** Metodo che aggiorna un oggetto Credenziali serializzato utilizzando una connessione esistente.
     * La connessione è gestita dal DAO chiamante.
     */
    @Override
    public void aggiornaPassword(Credenziali credenziali, Connection connection) throws SQLException {

        String sql = "{CALL AggiornaPasswordCredenziali(?, ?)}";

        if (credenziali.isPasswordHidden()) {
            throw new IllegalArgumentException(
                    "Le credenziali utilizzate possiedono PASSWORD_HIDDEN."
            );
        }

        //prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement
        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, credenziali.getUsername());
            statement.setString(2, credenziali.getPassword());

            statement.execute();
        }
    }


    /** Metodo che deserializza un oggetto Credenziali utilizzando una connessione esistente.
     * La connessione è gestita dal DAO chiamante.
     */
    public Credenziali getCredenzialiPasswordHidden(String username, Connection connection) throws SQLException{

        // Verifica se le credenziali sono già presenti in memoria
        Credenziali credenziali = cache.get(username);
        if (credenziali != null) {
            return credenziali;
        }

        String sql = "{CALL CercaCredenzialiPasswordHidden(?)}";

        try (PreparedStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                // Restituisce l'oggetto Credenziali deserializzato
                if (resultSet.next()) {
                    return new Credenziali(
                            resultSet.getString("NomeUtente"),
                            Ruolo.valueOf(resultSet.getString("Ruolo"))
                    );
                }

                // Se non trova oggetto Credenziali che possiede username, restituisce null
                return null;
            }

        }
    }


    // Metodo invocato da altre DAO per aggiornare la cache di Credenziali, in seguito al commit
    @Override
    public void aggiornaCache(Credenziali credenziali) {

        Credenziali credenzialiInCache =
                cache.get(credenziali.getUsername());

        // Evita di sostituire credenziali complete con credenziali prive di password
        if (credenzialiInCache != null
                && !credenzialiInCache.isPasswordHidden()
                && credenziali.isPasswordHidden()) {
            return;
        }

        cache.put(credenziali.getUsername(), credenziali);
    }
}
