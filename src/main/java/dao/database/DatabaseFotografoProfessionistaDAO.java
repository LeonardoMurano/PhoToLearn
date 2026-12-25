package dao.database;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import dao.interfacce.database.DatabaseCredenzialiDAOPersistence;
import dao.interfacce.database.DatabaseFotografiaDAOPersistence;
import dao.interfacce.FotografoProfessionistaDAO;
import dao.interfacce.database.DatabaseFotografoProfessionistaDAOPersistence;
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

public class DatabaseFotografoProfessionistaDAO
        extends DatabaseAbstractDAO
        implements FotografoProfessionistaDAO, DatabaseFotografoProfessionistaDAOPersistence
{

    private final DatabaseCredenzialiDAOPersistence credenzialiDAOPersistence;
    private final DatabaseFotografiaDAOPersistence fotografiaDAOPersistence;

    // Cache dei fotografi professionisti con fotografie caricate,
    // indicizzati per username
    private final Map<String, FotografoProfessionista> cache = new HashMap<>();

    // Cache dei fotografi professionisti deserializzati tramite paginazione,
    // indicizzati per username
    private final Map<String, FotografoProfessionista> cachePaginazione = new HashMap<>();


    // costruttore DatabaseFotografoProfessionistaDAO
    public DatabaseFotografoProfessionistaDAO(
            DatabaseCredenzialiDAOPersistence credenzialiDAOPersistence,
            DatabaseFotografiaDAOPersistence fotografiaDAOPersistence) {
        super();
        this.credenzialiDAOPersistence = Objects.requireNonNull(credenzialiDAOPersistence);
        this.fotografiaDAOPersistence = Objects.requireNonNull(fotografiaDAOPersistence);
    }


    // Metodo che restituisce il profilo di un FotografoProfessionista date le sue Credenziali
    @Override
    public FotografoProfessionista findByCredentials(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        String username = credenziali.getUsername();

        // 1 - Verifica se il fotografo professionista è già presente nella cache dei profili completi
        FotografoProfessionista fotografoProfessionista = cache.get(username);

        if (fotografoProfessionista != null) {
            return fotografoProfessionista;
        }


        fotografoProfessionista = cachePaginazione.get(username);

        // 2 - Verifica se è necessario effettuare accesso al database
        // Se un oggetto FotografoProfessionista è presente in cachePaginazione ed è completo,
        // è sufficiente aggiornare le cache senza accedere al database.
        if (fotografoProfessionista == null
                || !fotografoProfessionista.getFlagFotografieCaricate()) {

            //recupera connessione al db
            //try-with-resources: al termine del blocco try, invoca la chiusura di connection
            try (Connection connection = getConnection()) {

                connection.setAutoCommit(false);

                // 3 - Determina quali dati è necessario recuperare dal database

                // Verifica se il fotografo professionista è già presente in paginazioneCache
                if (fotografoProfessionista != null) {

                    // Recupera esclusivamente le fotografie composte dal FotografoProfessionista
                    eseguiTransazioneRecuperoFotografie(fotografoProfessionista, connection);

                } else {

                    // Se non presente in nessuna cache, esegue il recupero completo dal database
                    fotografoProfessionista = eseguiTransazioneRecuperoCompletoProfilo(
                            credenziali,
                            connection
                    );

                }

            } catch (SQLException ex) {
                throw handleSQLException("Errore nella gestione della connessione al database.", ex);
            }
        }

        // 4 - Aggiorna le cache
        if (fotografoProfessionista != null) {

            // Inserisce FotografoProfessionista completo deserializzato in cache
            cache.put(username, fotografoProfessionista);

            // Rimuove FotografoProfessionista dalla cachePaginazione, se presente
            cachePaginazione.remove(username);
        }

        return fotografoProfessionista;
    }


    // Coordina la transazione per la deserializzazione di un FotografoProfessionista
    private FotografoProfessionista eseguiTransazioneRecuperoCompletoProfilo(
            Credenziali credenziali,
            Connection connection) {

        String sql = "{CALL CercaFotografoProfessionista(?)}";

        FotografoProfessionista fotografoProfessionista;
        List<Fotografia> fotografie;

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

            // 2 - Recupera tutte le fotografieFotografoProfessionista del fotografo professionista
            fotografie = caricaFotografie(
                    fotografoProfessionista,
                    connection
            );

            // Esegue il commit di entrambe le operazioni di deserializzazione
            connection.commit();

        } catch (SQLException ex) {

            coordinaRollback(connection, ex);

            throw handleSQLException("Errore durante il recupero del profilo del fotografo professionista.", ex);

        } catch (RuntimeException ex) {

            coordinaRollback(connection, ex);

            throw ex;
        }

        // Completa la costruzione del fotografo professionista
        fotografoProfessionista.caricaListaFotografie(fotografie);

        // Inserisce gli oggetti Fotografia nella cache di FotografiaDAO
        fotografiaDAOPersistence.confermaAssociazioniFotografie();

        return fotografoProfessionista;
    }


    // Coordina la transazione per il caricamento delle fotografie
    private void eseguiTransazioneRecuperoFotografie(
            FotografoProfessionista fotografoProfessionista,
            Connection connection
    ) {

        List<Fotografia> fotografie;

        try {

            // Recupera e associa le fotografie a un FotografoProfessionista
            fotografie = caricaFotografie(
                    fotografoProfessionista,
                    connection
            );

            // Esegue il commit delle operazioni di deserializzazione
            connection.commit();

        } catch (SQLException ex) {

            coordinaRollback(connection, ex);

            throw handleSQLException(
                    "Errore durante il caricamento delle fotografie del fotografo professionista.",
                    ex
            );

        } catch (RuntimeException ex) {

            coordinaRollback(connection, ex);

            throw ex;
        }

        // Completa la costruzione del fotografo professionista
        fotografoProfessionista.caricaListaFotografie(fotografie);

        // Inserisce gli oggetti Fotografia nella cache di FotografiaDAO
        fotografiaDAOPersistence.confermaAssociazioniFotografie();
    }


    // Metodo che recupera e associa le fotografie a un FotografoProfessionista
    private List<Fotografia> caricaFotografie(
            FotografoProfessionista fotografoProfessionista,
            Connection connection
    ) {
        // Recupera tutte le fotografieFotografoProfessionista del fotografo professionista
        // delegata a metodo di FotografiaDAO
        return fotografiaDAOPersistence
                .findByFotografo(
                        fotografoProfessionista.getEmail(),
                        connection
                );
    }


    // Metodo di coordinamento della gestione del rollback nel caso di transazione fallita
    // che interessa FotografoProfessionistaDatabaseDAO e FotografiaDAOPersistence
    private void coordinaRollback(Connection connection, Exception ex) {

        // Se la transazione non va a buon fine esegue il rollback
        rollback(connection, ex);

        // Svuota la cache temporanea di FotografiaDAO
        fotografiaDAOPersistence.annullaAssociazioniFotografie();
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

        String username = profilo.getCredenziali().getUsername();

        // Rimuove eventuali versioni precedenti del profilo dalla cache
        cache.remove(username);
        cachePaginazione.remove(username);

        // Inserisce il profilo nella cache completa soltanto se le fotografie sono caricate
        if (profilo.getFlagFotografieCaricate()) {
            cache.put(username, profilo);
        }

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

        String username = profiloAggiornato.getCredenziali().getUsername();


        // Aggiorna le cache di DatabaseFotografoProfessionistaDAO
        if (profiloAggiornato.getFlagFotografieCaricate()) {

            // Profilo completo: elimina l'eventuale versione parziale e aggiorna la cache completa
            cachePaginazione.remove(username);
            cache.put(username, profiloAggiornato);
        } else {

            // Profilo parziale: elimina l'eventuale versione completa e aggiorna la cache parziale
            cache.remove(username);
            cachePaginazione.put(username, profiloAggiornato);
        }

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


    // metodo che restituisce una pagina di oggetti FotografoProfessionista
    @Override
    public List<FotografoProfessionista> findPagina(
            int numeroPagina,
            int dimensionePagina
    ) {

        if (numeroPagina < 0) {
            throw new IllegalArgumentException(
                    "Il numero della pagina non può essere negativo"
            );
        }

        if (dimensionePagina <= 0) {
            throw new IllegalArgumentException(
                    "La dimensione della pagina deve essere positiva"
            );
        }

        // Calcola l'offset della pagina
        long offset = (long) numeroPagina * dimensionePagina;

        List<FotografoProfessionista> fotografi = new ArrayList<>();

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            fotografi = eseguiTransazioneFindPagina(
                    dimensionePagina,
                    offset,
                    connection);

        } catch (SQLException ex) {

            throw handleSQLException(
                    "Errore nella gestione della connessione al database.",
                    ex
            );
        }

        return fotografi;
    }


    private List<FotografoProfessionista> eseguiTransazioneFindPagina(
            int dimensionePagina,
            long offset,
            Connection connection
    ) {

        String sql1 = "{CALL CercaFotografiProfessionistiPaginati(?, ?)}";

        // Username dei fotografi appartenenti alla pagina richiesta
        List<String> usernamePagina = new ArrayList<>();

        // Profili che non erano presenti in nessuna delle due cache
        Map<String, FotografoProfessionista> nuoviProfili = new HashMap<>();

        // Lista di FotografoProfessionista deserializzati
        List<FotografoProfessionista> fotografiPagina = new ArrayList<>();


        // 1 - Recupera dal db lo username di ogni FotografoProfessionista appartenente alla pagina
        try (CallableStatement statement = connection.prepareCall(sql1)) {

            statement.setInt(1, dimensionePagina);
            statement.setLong(2, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    usernamePagina.add(resultSet.getString("username"));
                }
            }

            // 2 - Recupero delle istanze FotografoProfessionista, direttamente dalle cache se presenti
            for (String username : usernamePagina) {

                FotografoProfessionista fotografo =
                        recuperaDaCacheODatabase(
                                username,
                                connection,
                                nuoviProfili
                        );

                fotografiPagina.add(fotografo);
            }

            // esegue il commit di tutte le operazioni di deserializzazione
            connection.commit();

        } catch (SQLException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw handleSQLException(
                    "Errore durante il recupero della pagina di fotografi professionisti.",
                    ex
            );

        } catch (RuntimeException ex) {

            // Se la transazione non va a buon fine esegue il rollback
            rollback(connection, ex);

            throw ex;
        }

        // Esegue aggiornamento delle cache
        aggiornaCache(new ArrayList<>(nuoviProfili.values()));

        // Restituisce la lista di FotografoProfessionista deserializzati
        return fotografiPagina;

    }


    @Override
    public List<FotografoProfessionista> findProfessionistiConNotificheAttive(
            String emailAmatoriale,
            Connection connection,
            Map<String, FotografoProfessionista> nuoviProfili
    ) throws SQLException {

        Objects.requireNonNull(emailAmatoriale);
        Objects.requireNonNull(connection);
        Objects.requireNonNull(nuoviProfili);

        if (emailAmatoriale.isBlank()) {
            throw new IllegalArgumentException(
                    "L'email del fotografo amatoriale non può essere vuota."
            );
        }

        String sql = "{CALL CercaProfessionistiConNotificheAttive(?)}";

        List<FotografoProfessionista> fotografi = new ArrayList<>();

        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, emailAmatoriale);

            // 1 - Recupera username dei FotografoProfessionista composti da FotografoAmatoriale
            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    String username = resultSet.getString("username");

                    // 2 - Recupera oggetto FotografoProfessionista completamente deserializzato
                    FotografoProfessionista fotografo =
                            recuperaDaCacheODatabase(
                                    username,
                                    connection,
                                    nuoviProfili
                            );


                    // Aggiunge oggetto deserializzato alla lista restituita come risultato
                    fotografi.add(fotografo);
                }
            }

            return fotografi;
        }
    }


    @Override
    public void aggiornaCache(List<FotografoProfessionista> fotografi) {

        Objects.requireNonNull(fotografi);

        // Aggiunge alle cache ogni nuovo oggetto deserializzato
        for (FotografoProfessionista fotografo : fotografi) {

            String username = fotografo.getCredenziali().getUsername();

            // Se l'oggetto i-esimo non è presente nella cache completa, lo aggiunge in cachePaginazione
            if (!cache.containsKey(username)) {
                cachePaginazione.put(username, fotografo);
            }

            // Invoca l'aggiornamento della cache di credenzialiDAOPersistence
            credenzialiDAOPersistence.aggiornaCache(
                    fotografo.getCredenziali()
            );
        }
    }


    // Recupera un FotografoProfessionista dalle cache oppure dal database
    private FotografoProfessionista recuperaDaCacheODatabase(
            String username,
            Connection connection,
            Map<String, FotografoProfessionista> nuoviProfili
    ) throws SQLException {

        // 1 - Verifica presenza nella cache completa
        FotografoProfessionista fotografo = cache.get(username);

        // 2 - Verifica presenza nella cache di paginazione
        if (fotografo == null) {
            fotografo = cachePaginazione.get(username);
        }

        // 3 - Verifica presenza tra i profili già recuperati nella transazione
        if (fotografo == null) {
            fotografo = nuoviProfili.get(username);
        }

        // 4 - Se non presente, recupera il profilo dal database
        if (fotografo == null) {
            fotografo = recuperaFotografoProfessionistaByUsername(
                    username,
                    connection
            );

            nuoviProfili.put(username, fotografo);
        }

        return fotografo;
    }


    private FotografoProfessionista recuperaFotografoProfessionistaByUsername(
            String username,
            Connection connection
    ) throws SQLException {

        // 1 - Deserializzazione oggetto Credenziali composta da FotografoProfessionista
        Credenziali credenziali =
                credenzialiDAOPersistence.getCredenzialiPasswordHidden(
                        username,
                        connection
                );

        if (credenziali == null) {
            throw new PersistenceException(
                    "Credenziali non trovate per il fotografo professionista: "
                            + username
            );
        }


        // 2 - Deserializzazione oggetto FotografoProfessionista (fotografie composte escluse)
        String sql = "{CALL CercaFotografoProfessionista(?)}";

        try (CallableStatement statement = connection.prepareCall(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return ricostruisciFotografoProfessionista(
                            resultSet,
                            credenziali
                    );
                }

                throw new PersistenceException(
                        "Profilo non trovato per il fotografo professionista: "
                                + username
                );
            }
        }
    }


    // Metodo che ricostruisce un FotografoProfessionista a partire dal ResultSet (fotografie composte escluse)
    private FotografoProfessionista ricostruisciFotografoProfessionista(
            ResultSet resultSet,
            Credenziali credenziali
    ) throws SQLException {

        String nome = resultSet.getString("Nome");
        String cognome = resultSet.getString("Cognome");
        String email = resultSet.getString("Email");

        LocalDate dataNascita =
                resultSet.getObject("DataNascita", LocalDate.class);

        String descrizioneProfilo =
                resultSet.getString("DescrizioneProfilo");

        Set<Tematica> tematiche =
                estraiTematiche(resultSet.getString("Tematiche"));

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


    /** Metodo responsabile della costruzione di un Set di tematiche a partire dalla
     * tematicheString contenuta nel ResultSet: le tematiche deserializzate sono restituite in
     * sequenza in un'unica stringa, utilizzando come separatore il simbolo '|'.
     */
    private Set<Tematica> estraiTematiche(String tematicheString) {

        Set<Tematica> tematiche = new HashSet<>();

        if (tematicheString != null && !tematicheString.isBlank()) {

            String[] nomiTematiche = tematicheString.split("\\|");

            for (String nomeTematica : nomiTematiche) {
                try {
                    tematiche.add(Tematica.valueOf(nomeTematica));

                } catch (IllegalArgumentException ex) {
                    throw new PersistenceException(
                            "Tematica non riconosciuta nel database: " + nomeTematica,
                            ex
                    );
                }
            }
        }

        return tematiche;
    }
}
