package dao.database;

import dao.interfacce.database.DatabaseCredenzialiDAOPersistence;
import dao.interfacce.FotografoAmatorialeDAO;
import dao.interfacce.database.DatabaseFotografoAmatorialeDAOPersistence;
import dao.interfacce.database.DatabaseFotografoProfessionistaDAOPersistence;
import model.Credenziali;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class DatabaseFotografoAmatorialeDAO
        extends DatabaseAbstractDAO
        implements FotografoAmatorialeDAO, DatabaseFotografoAmatorialeDAOPersistence
{

    private final DatabaseCredenzialiDAOPersistence credenzialiDAOPersistence;
    private final DatabaseFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence;

    // cache dei fotografi amatoriali deserializzati, indicizzati per username
    private final Map<String, FotografoAmatoriale> cache = new HashMap<>();

    // costruttore DatabaseFotografoAmatorialeDAO
    public DatabaseFotografoAmatorialeDAO(
            DatabaseCredenzialiDAOPersistence credenzialiDAOPersistence,
            DatabaseFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence
    ) {
        super();
        this.credenzialiDAOPersistence = credenzialiDAOPersistence;
        this.fotografoProfessionistaDAOPersistence = fotografoProfessionistaDAOPersistence;
    }


    @Override
    public FotografoAmatoriale findByCredentials(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        // Verifica se il l'istanza di FotografoAmatoriale richiesta è già presente in cache
        FotografoAmatoriale fotografoAmatoriale =
                cache.get(credenziali.getUsername());

        if (fotografoAmatoriale != null) {
            return fotografoAmatoriale;
        }

        Map<String, FotografoProfessionista> nuoviProfiliProfessionisti = new HashMap<>();

        try (Connection connection = getConnection()) {

            connection.setAutoCommit(false);

            // Recupera il profilo completo del fotografo amatoriale
            fotografoAmatoriale = eseguiTransazioneFindByCredentials(
                    credenziali,
                    connection,
                    nuoviProfiliProfessionisti
            );

        } catch (SQLException ex) {
            throw handleSQLException(
                    "Impossibile recuperare il profilo del fotografo amatoriale.",
                    ex
            );
        }

        if (fotografoAmatoriale != null) {
            cache.put(credenziali.getUsername(), fotografoAmatoriale);

            fotografoProfessionistaDAOPersistence.aggiornaCache(
                    new ArrayList<>(nuoviProfiliProfessionisti.values())
            );
        }

        return fotografoAmatoriale;
    }


    private FotografoAmatoriale eseguiTransazioneFindByCredentials(
            Credenziali credenziali,
            Connection connection,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti
    ) {
        FotografoAmatoriale fotografoAmatoriale;

        try {
            // Recupera il profilo completo del fotografo amatoriale
            fotografoAmatoriale = ricostruisciFotografoAmatoriale(
                    credenziali,
                    connection,
                    nuoviProfiliProfessionisti
            );

            // Esegue il commit di entrambe le operazioni
            connection.commit();

        } catch (SQLException ex) {
            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException("Errore durante il recupero del fotografo amatoriale.", ex);

        } catch (RuntimeException ex) {
            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }

        return fotografoAmatoriale;
    }


    // metodo che serializza un oggetto FotografoAmatoriale rappresentante il profilo di un nuovo utente registrato al sistema
    @Override
    public void registra(FotografoAmatoriale profilo) {

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            // Esegue la transazione di registrazione
            eseguiTransazioneRegistrazione(connection, profilo);

        }catch (SQLException ex){
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }

        // Inserisce il nuovo oggetto nella cache
        cache.put(profilo.getCredenziali().getUsername(), profilo);

        // Inserisce l'oggetto Credenziali nella cache di CredenzialiDAO
        credenzialiDAOPersistence.aggiornaCache(profilo.getCredenziali());
    }


    // metodo che coordina la transazione per la serializzazione di un nuovo fotografo amatoriale
    private void eseguiTransazioneRegistrazione(Connection connection, FotografoAmatoriale profilo){

        String sql = "{CALL RegistraFotografoAmatoriale(?, ?, ?, ?, ?)}";

        try {

            // 1 - Serializzazione dell'oggetto Credenziali
            credenzialiDAOPersistence.registra(profilo.getCredenziali(), connection);

            // 2 - Serializzazione dell'oggetto FotografoAmatoriale
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, profilo.getEmail());
                statement.setString(2, profilo.getNome());
                statement.setString(3, profilo.getCognome());
                statement.setDate(4, java.sql.Date.valueOf(profilo.getDataNascita()));
                statement.setString(5, profilo.getCredenziali().getUsername());

                statement.execute();
            }

            // Esegue il commit di entrambe le operazioni
            connection.commit();

        } catch (SQLException ex) {
            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException("Errore durante la registrazione dell'utente.", ex);

        } catch (RuntimeException ex) {
            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }
    }


    /** Metodo che serializza le modifiche apportate a un oggetto FotografoAmatoriale
     *  rappresentante il profilo di un utente registrato al sistema
     */
    @Override
    public void aggiorna(FotografoAmatoriale profiloAggiornato){

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            // Esegue la transazione di aggiornamento
            eseguiTransazioneAggiornamento(connection, profiloAggiornato);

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


    // Metodo che coordina la transazione per l'aggiornamento del profilo di un fotografo amatoriale.
    private void eseguiTransazioneAggiornamento(Connection connection, FotografoAmatoriale profiloAggiornato) {

        String sql = "{CALL AggiornaFotografoAmatoriale(?, ?, ?, ?)}";

        try {

            // 1 - serializzazione modifiche oggetto Credenziali (delegata a metodo di CredenzialiDAO)
            credenzialiDAOPersistence.aggiornaPassword(
                    profiloAggiornato.getCredenziali(),
                    connection
            );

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

        } catch (SQLException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException("Errore durante l'aggiornamento del profilo.", ex);

        } catch (RuntimeException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }
    }

    // Metodo di aggiunta nello strato di persistenza di un FotografoProfessionista per il quale
    // il fotografoAmatoriale possiede notifiche attive
    @Override
    public void attivaNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        validaEmailNotifiche(emailAmatoriale, emailProfessionista);

        eseguiTransazioneAggiornamentoNotifiche(
                "{CALL AttivaNotifiche(?, ?)}",
                emailAmatoriale,
                emailProfessionista
        );
    }


    // Metodo di rimozione dallo strato di persistenza di un FotografoProfessionista per il quale
    // il fotografoAmatoriale possiede notifiche attive
    @Override
    public void disattivaNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        validaEmailNotifiche(emailAmatoriale, emailProfessionista);

        eseguiTransazioneAggiornamentoNotifiche(
                "{CALL DisattivaNotifiche(?, ?)}",
                emailAmatoriale,
                emailProfessionista
        );
    }


    private void validaEmailNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        Objects.requireNonNull(emailAmatoriale);
        Objects.requireNonNull(emailProfessionista);

        if (emailAmatoriale.isBlank() || emailProfessionista.isBlank()) {
            throw new IllegalArgumentException(
                    "Le email dei fotografi non possono essere vuote."
            );
        }
    }


    // Metodo di coordinamento della transazione di attivazione/disattivazione delle notifiche
    private void eseguiTransazioneAggiornamentoNotifiche(
            String sql,
            String emailAmatoriale,
            String emailProfessionista
    ) {
        try (Connection connection = getConnection()) {

            // La stored procedure passata dipende dal parametro attuale sql
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, emailAmatoriale);
                statement.setString(2, emailProfessionista);

                statement.execute();

            }

        } catch (SQLException ex) {

            throw handleSQLException("Errore durante la commutazione delle notifiche.", ex);
        }
    }


    // Restituisce una lista di FotografoAmatoriale tali da possedere notifiche attive verso
    // il FotografoProfessionista che possiede emailProfessionista
    @Override
    public List<FotografoAmatoriale> findAmatorialiConNotificheAttiveVerso(
            String emailProfessionista
    ) {
        Objects.requireNonNull(emailProfessionista);

        if (emailProfessionista.isBlank()) {
            throw new IllegalArgumentException(
                    "L'email del fotografo professionista non può essere vuota."
            );
        }

        List<FotografoAmatoriale> nuoviProfili = new ArrayList<>();

        Map<String, FotografoProfessionista> nuoviProfiliProfessionisti = new HashMap<>();

        List<FotografoAmatoriale> listaAmatoriali;

        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            // Esegue la transazione
            listaAmatoriali = eseguiTransazioneFindAmatorialiConNotificheAttiveVerso(
                    emailProfessionista,
                    connection,
                    nuoviProfili,
                    nuoviProfiliProfessionisti
            );

        } catch (SQLException ex) {
            throw handleSQLException(
                    "Errore nella gestione della connessione al database.",
                    ex
            );
        }

        // Aggiorna le cache
        for (FotografoAmatoriale profilo : nuoviProfili) {
            cache.put(profilo.getCredenziali().getUsername(), profilo);
            credenzialiDAOPersistence.aggiornaCache(profilo.getCredenziali());
        }

        fotografoProfessionistaDAOPersistence.aggiornaCache(
                new ArrayList<>(nuoviProfiliProfessionisti.values())
        );


        return listaAmatoriali;
    }


    private List<FotografoAmatoriale> eseguiTransazioneFindAmatorialiConNotificheAttiveVerso(
            String emailProfessionista,
            Connection connection,
            List<FotografoAmatoriale> nuoviProfili,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti
    ) {
        List<FotografoAmatoriale> listaAmatoriali = new ArrayList<>();
        List<String> usernames = new ArrayList<>();

        String sql = "{CALL CercaAmatorialiConNotificheAttive(?)}";

        try {

            // 1 - Recupera gli username dei fotografi amatoriali tali da
            // avere notifiche verso il FotografoProfessionista attive
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, emailProfessionista);

                try (ResultSet resultSet = statement.executeQuery()) {

                    while (resultSet.next()) {

                        usernames.add(resultSet.getString("username"));
                    }
                }
            }

            // Il resultSet viene chiuso prima di eseguire nuova query sulla stessa connection

            for (String username : usernames) {
                // 2 - Verifica se il profilo i-esimo è già presente nella cache
                FotografoAmatoriale profilo = cache.get(username);

                if (profilo == null) {

                    // 3 - Se non presente, recupera e ricostruisce il profilo i-esimo
                    profilo = recuperaFotografoAmatorialeByUsername(
                            username,
                            connection,
                            nuoviProfiliProfessionisti
                    );

                    // Aggiunge il profilo di FotografoAmatoriale i-esimo recuperato alla lista nuoviProfili
                    nuoviProfili.add(profilo);
                }

                // 4 - Aggiunge il profilo di FotografoAmatoriale i-esimo recuperato alla lista listaAmatoriali
                listaAmatoriali.add(profilo);

            }

            // Esegue il commit dell'intera transazione
            connection.commit();

        } catch (SQLException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException(
                    "Errore durante il recupero dei fotografi amatoriali.",
                    ex
            );

        } catch (RuntimeException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }

        return listaAmatoriali;
    }


    @Override
    public FotografoAmatoriale recuperaFotografoAmatorialeByUsernameAPI(
            String username,
            Connection connection,
            List<FotografoAmatoriale> nuoviProfiliAmatoriali,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti
    ) throws SQLException{

        Objects.requireNonNull(username);
        Objects.requireNonNull(connection);
        Objects.requireNonNull(nuoviProfiliAmatoriali);
        Objects.requireNonNull(nuoviProfiliProfessionisti);

        // 1 - Verifica se il FotografoAmatoriale richiesto è presente in cache
        FotografoAmatoriale profilo = cache.get(username);

        if (profilo == null) {

            // 2 - Se non presente, recupera e ricostruisce il FotografoAmatoriale dal database
            profilo = recuperaFotografoAmatorialeByUsername(
                    username,
                    connection,
                    nuoviProfiliProfessionisti
            );

            nuoviProfiliAmatoriali.add(profilo);
        }

        return profilo;
    }


    // Ricostruisce un profilo completo di FotografoAmatoriale, in cui la password non è presente
    private FotografoAmatoriale recuperaFotografoAmatorialeByUsername(
            String username,
            Connection connection,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti
    ) throws SQLException {

        // 1 - Recupera le credenziali senza password
        Credenziali credenziali =
                credenzialiDAOPersistence.getCredenzialiPasswordHidden(
                        username,
                        connection
                );

        // 2 - Recupera i dati anagrafici
        FotografoAmatoriale profilo =
                ricostruisciFotografoAmatoriale(credenziali, connection, nuoviProfiliProfessionisti);

        if (profilo == null) {
            throw new IllegalStateException(
                    "Impossibile recuperare il fotografo amatoriale con username: "
                            + username
            );
        }

        return profilo;
    }


    private FotografoAmatoriale ricostruisciFotografoAmatoriale(
            Credenziali credenziali,
            Connection connection,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti
    ) throws SQLException {

        String sql = "{CALL CercaFotografoAmatoriale(?)}";

        String nome;
        String cognome;
        String email;
        LocalDate dataNascita;

        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, credenziali.getUsername());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    return null;
                }

                nome = resultSet.getString("Nome");
                cognome = resultSet.getString("Cognome");
                email = resultSet.getString("Email");
                dataNascita = resultSet.getObject("DataNascita", LocalDate.class);
            }
        }

        // Recupera i professionisti verso cui il fotografo amatoriale
        // possiede notifiche attive.
        List<FotografoProfessionista> listaProfessionisti =
                fotografoProfessionistaDAOPersistence.findProfessionistiConNotificheAttive(
                        email,
                        connection,
                        nuoviProfiliProfessionisti
                );

        return new FotografoAmatoriale(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                listaProfessionisti
        );
    }


    @Override
    public void aggiornaCache(List<FotografoAmatoriale> nuoviProfili) {

        for (FotografoAmatoriale profilo : nuoviProfili) {

            cache.put(profilo.getCredenziali().getUsername(), profilo);
            credenzialiDAOPersistence.aggiornaCache(profilo.getCredenziali());
        }


    }
}
