package dao.database;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import dao.interfacce.credenziali.CredenzialiDAOPersistence;
import dao.interfacce.fotografia.FotografiaDAOPersistence;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import exception.PersistenceException;
import model.Credenziali;
import model.Fotografia;
import model.FotografoProfessionista;
import model.Tematica;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class DatabaseFotografoProfessionistaDAO extends DatabaseAbstractDAO implements FotografoProfessionistaDAO {

    private final CredenzialiDAOPersistence credenzialiDAOPersistence;
    private final FotografiaDAOPersistence fotografiaDAOPersistence;

    // cache dei fotografi professionisti deserializzati, indicizzati per username
    private final Map<String, FotografoProfessionista> cache = new HashMap<>();


    // costruttore DatabaseFotografoAmatorialeDAO
    public DatabaseFotografoProfessionistaDAO(
            CredenzialiDAOPersistence credenzialiDAOPersistence,
            FotografiaDAOPersistence fotografiaDAOPersistence) {
        super();
        this.credenzialiDAOPersistence = credenzialiDAOPersistence;
        this.fotografiaDAOPersistence = fotografiaDAOPersistence;
    }


    // Metodo che restituisce il profilo di un FotografoProfessionista date le sue Credenziali
    @Override
    public FotografoProfessionista findByCredentials(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        // Verifica se il fotografo professionista è già presente in memoria
        FotografoProfessionista fotografoProfessionista = cache.get(credenziali.getUsername());
        if (fotografoProfessionista != null) {
            return fotografoProfessionista;
        }

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            connection.setAutoCommit(false);

            fotografoProfessionista = eseguiTransazioneFindByCredentials(
                    credenziali,
                    connection
            );

        } catch (SQLException ex){
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }

        // Inserisce il nuovo oggetto deserializzato nella cache
        if (fotografoProfessionista != null) {
            cache.put(
                    credenziali.getUsername(),
                    fotografoProfessionista
            );

            // Inserisce gli oggetti Fotografia nella cache di FotografiaDAO
            fotografiaDAOPersistence.confermaAssociazioniFotografie();
        }

        return fotografoProfessionista;
    }


    // Coordina la transazione per la deserializzazione di un FotografoProfessionista
    private FotografoProfessionista eseguiTransazioneFindByCredentials(
            Credenziali credenziali,
            Connection connection) {

        String sql = "{CALL CercaFotografoProfessionista(?)}";

        FotografoProfessionista fotografoProfessionista;

        try {

            // 1 - Recupera i dati del fotografo professionista
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, credenziali.getUsername());

                // Esegue la query
                try (ResultSet resultSet = statement.executeQuery()) {

                    // Se il resultSet è vuoto, restituisce null
                    if (!resultSet.next()) {
                        connection.rollback();
                        return null;
                    }

                    // Altrimenti, costruisce oggetto FotografoProfessionista
                    fotografoProfessionista =
                            ricostruisciFotografoProfessionista(
                                    resultSet,
                                    credenziali
                            );
                }
            }

            // 2 - Recupera tutte le fotografieFotografoProfessionista del fotografo professionista (delegata a metodo di FotografiaDAO)
            List<Fotografia> fotografieFotografoProfessionista =
                    fotografiaDAOPersistence.findByFotografo(
                            fotografoProfessionista.getEmail(),
                            connection
                    );

            // 3 - Completa la costruzione del fotografo professionista
            for (Fotografia fotografia : fotografieFotografoProfessionista) {
                fotografoProfessionista.addFotografia(fotografia);
            }

            // Esegue il commit di entrambe le operazioni di serializzazione
            connection.commit();

        } catch (SQLException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            // Svuota la cache temporanea di FotografiaDAO
            fotografiaDAOPersistence.annullaAssociazioniFotografie();

            throw handleSQLException("Errore durante il recupero del profilo del fotografo professionista.", ex);

        } catch (RuntimeException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            // Svuota la cache temporanea di FotografiaDAO
            fotografiaDAOPersistence.annullaAssociazioniFotografie();

            throw ex;
        }

        return fotografoProfessionista;
    }


    // Metodo che ricostruisce un FotografoProfessionista a partire dal ResultSet
    private FotografoProfessionista ricostruisciFotografoProfessionista(ResultSet resultSet, Credenziali credenziali) throws SQLException {


        //memorizza gli attributi in comune a tutte le ennuple del resultSet
        String nome = resultSet.getString("Nome");
        String cognome = resultSet.getString("Cognome");
        String email = resultSet.getString("Email");
        LocalDate dataNascita = resultSet.getObject("DataNascita", LocalDate.class);
        String descrizioneProfilo = resultSet.getString("DescrizioneProfilo");

        Set<Tematica> tematiche = new HashSet<>();

        //memorizza i valori dell'attributo NomeTematica, diversi per ogni ennupla del resultSet
        do {
            String nomeTematica = resultSet.getString("NomeTematica");

            //l'if serve a gestire il caso in cui un FotografoProfessionista non possiede nessuna tematica associata
            if (nomeTematica != null) {
                try {
                    //aggiunge la tematica i-esima al Set tematiche, dopo averla mappata nell'enum Tematica
                    tematiche.add(Tematica.valueOf(nomeTematica));

                } catch (IllegalArgumentException ex) {
                    throw new PersistenceException("Tematica non riconosciuta nel database: " + nomeTematica, ex);
                }
            }

        } while (resultSet.next());

        // Ricostruisce il profilo del fotografoProfessionista professionista a partire dai dati recuperati dal database
        InizializzazioneProfiloProfessionistaBean specificheFotPro =
                new InizializzazioneProfiloProfessionistaBean(
                        descrizioneProfilo,
                        tematiche,
                        null
                );

        return new FotografoProfessionista(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                specificheFotPro
        );
    }


    // Metodo che serializza un oggetto FotografoProfessionista rappresentante il profilo di un nuovo utente registrato al sistema
    @Override
    public void registra(FotografoProfessionista profilo) {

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


    // Coordina la transazione per la registrazione di un fotografo professionista
    private void eseguiTransazioneRegistrazione(Connection connection, FotografoProfessionista profilo) {

        String sql = "{CALL RegistraFotografoProfessionista(?, ?, ?, ?, ?, ?)}";

        try {

            // 1 - serializzazione oggetto Credenziali (delegata a metodo di CredenzialiDAO)
            credenzialiDAOPersistence.registra(profilo.getCredenziali(), connection);

            // 2 - serializzazione oggetto FotografoProfessionista
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, profilo.getEmail());
                statement.setString(2, profilo.getNome());
                statement.setString(3, profilo.getCognome());
                statement.setDate(4, java.sql.Date.valueOf(profilo.getDataNascita()));
                statement.setString(5, profilo.getDescrizioneProfilo());
                statement.setString(6, profilo.getCredenziali().getUsername());

                statement.execute();
            }

            // esegue il commit di entrambe le operazioni di serializzazione
            connection.commit();

        } catch (SQLException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException(
                    "Errore durante la registrazione dell'utente.",
                    ex
            );

        } catch (RuntimeException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }
    }


    /** Metodo che serializza le modifiche apportate a un oggetto FotografoProfessionista
     *  rappresentante il profilo di un utente registrato al sistema
     */
    @Override
    public void aggiorna(FotografoProfessionista profiloAggiornato){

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
        credenzialiDAOPersistence.aggiornaCache(
                profiloAggiornato.getCredenziali()
        );
    }


    // Coordina la transazione per l'aggiornamento del profilo di un fotografo professionista
    private void eseguiTransazioneAggiornamento(Connection connection, FotografoProfessionista profiloAggiornato) {

        String sql = "{CALL AggiornaFotografoProfessionista(?, ?, ?, ?, ?)}";

        try {

            // 1 - serializzazione modifiche oggetto Credenziali (delegata a metodo di CredenzialiDAO)
            credenzialiDAOPersistence.aggiornaPassword(
                    profiloAggiornato.getCredenziali(),
                    connection
            );

            // 2 - serializzazione modifiche oggetto FotografoProfessionista
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, profiloAggiornato.getEmail());
                statement.setString(2, profiloAggiornato.getNome());
                statement.setString(3, profiloAggiornato.getCognome());
                statement.setDate(4, java.sql.Date.valueOf(profiloAggiornato.getDataNascita()));
                statement.setString(5, profiloAggiornato.getDescrizioneProfilo());

                statement.execute();
            }

            // 3 - serializzazione modifiche tematiche associate al profilo del FotografoProfessionista
            aggiornaTematiche(profiloAggiornato, connection);

            // esegue il commit di tutte le operazioni di serializzazione
            connection.commit();

        } catch (SQLException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException(
                    "Errore durante l'aggiornamento del profilo.",
                    ex
            );

        } catch (RuntimeException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }
    }


    // metodo che aggiorna le associazioni FotografoProfessionista<-->Tematica serializzate
    private void aggiornaTematiche(FotografoProfessionista profiloAggiornato, Connection connection) throws SQLException {

        String sql1 = "{CALL EliminaTematicheFotografoProfessionista(?)}";
        String sql2 = "{CALL InserisciTematicaFotografoProfessionista(?, ?)}";

        // 1 - elimina le vecchie associazioni FotografoProfessionista<-->Tematica
        try (CallableStatement statement = connection.prepareCall(sql1)) {

            statement.setString(1, profiloAggiornato.getEmail());
            statement.execute();
        }

        // 2 - inserisce le nuove associazioni FotografoProfessionista<-->Tematica
        // ciclo foreach: un'iterazione per ogni elemento del Set ProfiloAggiornato.getTematiche()
        for (Tematica tematica : profiloAggiornato.getTematiche()) {

            // inserisce associazione FotografoProfessionista<-->Tematica i-esima
            try (CallableStatement statement = connection.prepareCall(sql2)) {

                statement.setString(1, profiloAggiornato.getEmail());
                statement.setString(2, tematica.name());

                statement.execute();
            }
        }
    }
}
