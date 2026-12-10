package dao.database;

import dao.interfacce.credenziali.CredenzialiDAOPersistence;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAOPersistence;
import model.Credenziali;
import model.FotografoAmatoriale;
import model.UtenteRegistrato;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseFotografoAmatorialeDAO extends DatabaseAbstractDAO implements FotografoAmatorialeDAO {

    private final CredenzialiDAOPersistence credenzialiDAOPersistence;
    private final UtenteRegistratoDAOPersistence utenteRegistratoDAOPersistence;

    // cache dei fotografi amatoriali deserializzati, indicizzati per username
    private final Map<String, FotografoAmatoriale> cache = new HashMap<>();

    // costruttore DatabaseFotografoAmatorialeDAO
    public DatabaseFotografoAmatorialeDAO(
            CredenzialiDAOPersistence credenzialiDAOPersistence,
            UtenteRegistratoDAOPersistence utenteRegistratoDAOPersistence
    ) {
        super();
        this.credenzialiDAOPersistence = credenzialiDAOPersistence;
        this.utenteRegistratoDAOPersistence = utenteRegistratoDAOPersistence;
    }

    // metodo che restituisce un oggetto FotografoAmatoriale, date le sue credenziali
    @Override
    public FotografoAmatoriale findByCredentials(Credenziali credenziali) {

        // verifica se il fotografoAmatoriale amatoriale è già presente in memoria
        FotografoAmatoriale fotografoAmatoriale = cache.get(credenziali.getUsername());
        if (fotografoAmatoriale != null) {
            return fotografoAmatoriale;
        }

        String sql = "{CALL CercaFotografoAmatoriale(?)}";

        String nome;
        String cognome;
        String email;
        LocalDate dataNascita;

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, credenziali.getUsername());

            //esegue la query
            //try-with-resources: al termine del blocco try, invoca la chiusura di resultSet
            try (ResultSet resultSet = statement.executeQuery()) {

                //se il resultSet è vuoto, restituisci null
                if (!resultSet.next()) {
                    return null;
                }

                //altrimenti, memorizza il contenuto del resultSet
                nome = resultSet.getString("Nome");
                cognome = resultSet.getString("Cognome");
                email = resultSet.getString("Email");
                dataNascita = resultSet.getObject("DataNascita", LocalDate.class);
            }
        }catch (SQLException ex){
            throw handleSQLException("Impossibile recuperare il profilo del fotografoAmatoriale amatoriale.", ex);
        }

        // Recupera la lista dei fotografi professionisti per i quali il fotografoAmatoriale amatoriale ha attivato le notifiche
        List<UtenteRegistrato> listaProfessionisti =
                utenteRegistratoDAOPersistence.findProfessionistiConNotificheAttive(email);

        // Ricostruisce il profilo del fotografo amatoriale a partire dai dati recuperati dal database.
        fotografoAmatoriale = new FotografoAmatoriale(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                listaProfessionisti
        );

        // Inserisce il nuovo oggetto nella cache
        cache.put(credenziali.getUsername(), fotografoAmatoriale);

        return fotografoAmatoriale;
    }


    // metodo che serializza un oggetto FotografoAmatoriale rappresentante il profilo di un nuovo utente registrato al sistema
    @Override
    public void registra(FotografoAmatoriale profilo) {

        String sql = "{CALL RegistraFotografoAmatoriale(?, ?, ?, ?, ?)}";

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            try {
                // 1 - serializzazione oggetto Credenziali (delegata a metodo di CredenzialiDAO)
                credenzialiDAOPersistence.registra(profilo.getCredenziali(), connection);

                // 2 - serializzazione oggetto FotografoAmatoriale
                try (CallableStatement statement = connection.prepareCall(sql)) {

                    statement.setString(1, profilo.getEmail());
                    statement.setString(2, profilo.getNome());
                    statement.setString(3, profilo.getCognome());
                    statement.setDate(4, java.sql.Date.valueOf(profilo.getDataNascita()));
                    statement.setString(5, profilo.getCredenziali().getUsername());

                    statement.execute();
                }

                // esegue il commit di entrambe le operazioni di serializzazione
                connection.commit();

            } catch (SQLException | RuntimeException ex) {

                // Se la transazione non va a buon fine esegue il rollback
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    // Se il rollback fallisce, associamo la nuova eccezione sollevata
                    // all'eccezione originale ex come 'eccezione soppressa'
                    ex.addSuppressed(rollbackException);
                }

                // Converte SQLException in PersistenceException,
                // preservando le RuntimeException già applicative
                if (ex instanceof SQLException sqlException) {
                    throw handleSQLException("Errore durante la registrazione dell'utente.", sqlException);
                }

                throw ex;
            }

        }catch (SQLException ex){
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }

        // Inserisce il nuovo oggetto nella cache
        cache.put(profilo.getCredenziali().getUsername(), profilo);

        // Inserisce l'oggetto Credenziali nella cache di CredenzialiDAO
        credenzialiDAOPersistence.aggiornaCache(profilo.getCredenziali());
    }


    /** Metodo che serializza le modifiche apportate a un oggetto FotografoAmatoriale
     *  rappresentante il profilo di un utente registrato al sistema
     */
    @Override
    public void aggiorna(FotografoAmatoriale profiloAggiornato){

        String sql = "{CALL AggiornaFotografoAmatoriale(?, ?, ?, ?)}";

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            try {

                // 1 - serializzazione modifiche oggetto Credenziali (delegata a metodo di CredenzialiDAO)
                credenzialiDAOPersistence.aggiornaPassword(profiloAggiornato.getCredenziali(), connection);

                // 2 - serializzazione modifiche oggetto FotografoAmatoriale
                try (CallableStatement statement = connection.prepareCall(sql)) {

                    statement.setString(1, profiloAggiornato.getEmail());
                    statement.setString(2, profiloAggiornato.getNome());
                    statement.setString(3, profiloAggiornato.getCognome());
                    statement.setDate(4, java.sql.Date.valueOf(profiloAggiornato.getDataNascita()));

                    statement.execute();
                }

                // esegue il commit di entrambe le operazioni di serializzazione
                connection.commit();

            } catch (SQLException | RuntimeException ex) {

                // Se la transazione non va a buon fine esegue il rollback
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    // Se il rollback fallisce, associamo la nuova eccezione sollevata
                    // all'eccezione originale ex come 'eccezione soppressa'
                    ex.addSuppressed(rollbackException);
                }

                // Converte SQLException in PersistenceException,
                // preservando le RuntimeException già applicative
                if (ex instanceof SQLException sqlException) {
                    throw handleSQLException("Errore durante l'aggiornamento del profilo.", sqlException);
                }

                throw ex;
            }

        } catch (SQLException ex) {
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }

        // Inserisce l'oggetto nella cache
        // Se l'oggetto modificato era presente in cache, lo sostituisce con la versione aggiornata
        cache.put(profiloAggiornato.getCredenziali().getUsername(), profiloAggiornato);

        // Inserisce l'oggetto Credenziali nella cache di CredenzialiDAO
        // Se l'oggetto modificato era presente in cache, lo sostituisce con la versione aggiornata
        credenzialiDAOPersistence.aggiornaCache(profiloAggiornato.getCredenziali());
    }
}
