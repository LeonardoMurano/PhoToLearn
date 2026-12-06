package dao.database;

import dao.CredenzialiDAO;
import model.Credenziali;
import model.Ruolo;

import java.sql.*;

public class DatabaseCredenzialiDAO extends DatabaseAbstractDAO implements CredenzialiDAO {

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    //metodo che restituisce un oggetto Credenziali, dato un nomeUtente
    public Credenziali findByUsername(String nomeUtente) {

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
                    return new Credenziali(
                            resultSet.getString("NomeUtente"),
                            resultSet.getString("Password"),
                            Ruolo.valueOf(resultSet.getString("Ruolo"))
                    );
                }

                //altrimenti, restituisci null
                return null;
            }
        }catch (SQLException ex){
            throw handleSQLException("Errore durante il recupero delle credenziali.", ex);
        }
    }


    //metodo che verifica l'esistenza di un'entity serializzata con un determinato username
    public boolean existsByUsername(String username) {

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
     * Visibilità package-private (nessun modificatore): il metodo può essere invocato solo da classi dello stesso package
     */
    void registra(Credenziali credenziali, Connection connection) throws SQLException {

        String sql = "{CALL RegistraCredenziali(?, ?, ?)}";

        //prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement
        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, credenziali.getUsername());
            statement.setString(2, credenziali.getPassword());
            statement.setString(3, credenziali.getRuolo().name());

            statement.execute();
        }
    }
}
