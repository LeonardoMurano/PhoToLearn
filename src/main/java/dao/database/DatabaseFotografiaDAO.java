package dao.database;

import dao.interfacce.datiexiffotografia.DatiExifFotografiaDAOPersistence;
import dao.interfacce.fotografia.FotografiaDAO;
import model.DatiExifFotografia;
import model.Fotografia;
import model.FotografoProfessionista;

import java.sql.*;
import java.util.*;

public class DatabaseFotografiaDAO extends DatabaseAbstractDAO implements FotografiaDAO {

    private final DatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence;

    // cache delle fotografie deserializzate, indicizzati per email del FotografoProfessionista che le compone
    private final Map<String, List<Fotografia>> cache = new HashMap<>();

    // lista ausiliare, utilizzata per verificare se List<Fotografia> di una entry di cache è completa o parziale
    private final Map<String, Boolean> caricamentoCompleto = new HashMap<>();


    // Costruttore DatabaseFotografiaDAO
    public DatabaseFotografiaDAO(DatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence) {
        super();
        this.datiExifFotografiaDAOPersistence = datiExifFotografiaDAOPersistence;
    }


    // Metodo che serializza un oggetto Fotografia associandolo al profilo dell'utente autenticato
    @Override
    public void registra(
            Fotografia fotografia,
            FotografoProfessionista profilo
    ) {

        // Recupera connessione al db
        // Try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            // Imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            // Esegue la transazione di registrazione
            eseguiTransazioneRegistrazione(
                    connection,
                    fotografia,
                    profilo
            );

        } catch (SQLException ex) {
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }


        /** Inserisce il nuovo oggetto Fotografia nella cache:
         * computeIfAbsent() aggiunge Fotografia alla lista con indice profilo se già esiste tale entry nella cache,
         * altrimenti crea la entry indicizzata per profilo.
         */
        cache.computeIfAbsent(profilo.getEmail(), email -> new ArrayList<>()).add(fotografia);
    }


    // Metodo che coordina la transazione per la serializzazione di una nuova fotografia
    private void eseguiTransazioneRegistrazione(
            Connection connection,
            Fotografia fotografia,
            FotografoProfessionista profilo) {

        try {

            // 1 - Serializzazione dell'oggetto Fotografia
            long idFotografia = insertFotografia(
                    connection,
                    fotografia,
                    profilo
            );

            // 2 - Serializzazione dell'oggetto DatiExifFotografia composto da Fotografia
            datiExifFotografiaDAOPersistence.registra(
                    fotografia.getDatiExifFotografia(),
                    idFotografia,
                    connection
            );

            // Esegue il commit di entrambe le operazioni
            connection.commit();

        } catch (SQLException ex) {

            rollback(connection, ex);

            throw handleSQLException("Errore durante la registrazione della fotografia.", ex);

        } catch (RuntimeException ex) {

            rollback(connection, ex);

            throw ex;
        }
    }


    // Metodo che realizza l'inserimento di una nuova istanza di Fotografia nel database
    private long insertFotografia(
            Connection connection,
            Fotografia fotografia,
            FotografoProfessionista fotografoProfessionista) throws SQLException {

        String sql = "{CALL RegistraFotografia(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, fotografia.getNome());
            statement.setBytes(2, fotografia.getContenuto());
            statement.setString(3, fotografia.getLuogoScatto());
            statement.setString(4, fotografia.getDescrizioneFotografia());
            statement.setString(5, fotografoProfessionista.getEmail());

            statement.registerOutParameter(6, Types.BIGINT);

            statement.execute();

            // Restituisce il valore restituito dal sesto parametro della stored procedure (FotoID)
            return statement.getLong(6);
        }
    }


    @Override
    public Fotografia findByFotografo(
            FotografoProfessionista fotografoProfessionista,
            int indice
    ) {
        Objects.requireNonNull(fotografoProfessionista);

        if (indice < 0) {
            throw new IllegalArgumentException(
                    "L'indice della fotografia non può essere negativo."
            );
        }

        // Recupera la lista di fotografie presenti nella cache associate all'email del FotografoProfessionista
        String email = fotografoProfessionista.getEmail();
        List<Fotografia> fotografie = cache.get(email);

        // Determina il numero di fotografie presenti nella cache associate all'email del FotografoProfessionista
        // Se nella cache non esiste entry associata all'email del FotografoProfessionista, counterFotografieCaricate = 0
        int counterFotografieCaricate;
        if (fotografie == null) {
            counterFotografieCaricate = 0;
        } else {
            counterFotografieCaricate = fotografie.size();
        }

        // Verifica se la fotografia i-esima è già presente nella cache
        if (indice < counterFotografieCaricate) {
            return fotografie.get(indice);
        }

        // Verifica se sono già state caricate tutte le fotografie composte dal FotografoProfessionista
        if (Boolean.TRUE.equals(caricamentoCompleto.get(email))) {
            return null;
        }

        // Consente esclusivamente il recupero della fotografia successiva o precedenti
        // Necessario per mantenere la sequenzialità nella cache
        if (indice != counterFotografieCaricate) {
            throw new IllegalArgumentException(
                    "È possibile recuperare soltanto la fotografia successiva o fotografia precedenti."
            );
        }

        Fotografia fotografiaRecuperata;
        // Recupera connessione al db
        // Try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            // Imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            // Esegue la transazione di recupero della fotografia
            fotografiaRecuperata = eseguiTransazioneRecupero(
                    fotografoProfessionista,
                    indice,
                    connection
            );

        } catch (SQLException ex) {
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }

        // Se non esiste una fotografia in questa posizione,
        // sono state caricate tutte le fotografie del FotografoProfessionista
        if (fotografiaRecuperata == null) {
            caricamentoCompleto.put(email, true);
            return null;
        }

        // Altrimenti, aggiorna la cache inserendovi la fotografia deserializzata.
        cache.computeIfAbsent(email, chiave -> new ArrayList<>())
                .add(fotografiaRecuperata);

        caricamentoCompleto.put(email, false);

        // Restituisce l'oggetto Fotografia deserializzato
        return fotografiaRecuperata;
    }


    private Fotografia eseguiTransazioneRecupero(
            FotografoProfessionista fotografoProfessionista,
            int indice,
            Connection connection
    ) {

        String sql = "{CALL CercaFotografiaFotografo(?, ?)}";

        long idFotografia;
        Fotografia fotografia;
        DatiExifFotografia datiExifFotografia;

        try {

            // 1 - deserializzazione oggetto Fotografia
            try (CallableStatement statement = connection.prepareCall(sql)) {

                statement.setString(1, fotografoProfessionista.getNome());
                statement.setInt(2, indice);

                try (ResultSet resultSet = statement.executeQuery()) {

                    // Verifica se esiste una fotografia nella posizione richiesta
                    if (!resultSet.next()) {
                        return null;
                    }

                    String nome = resultSet.getString("NomeFile");
                    byte[] contenuto = resultSet.getBytes("FileFotografia");
                    String luogoScatto = resultSet.getString("Luogo");
                    String descrizioneFotografia = resultSet.getString("DescrizioneFoto");

                    // Costruisce l'oggetto Fotografia deserializzato
                    fotografia = new Fotografia(
                            nome,
                            contenuto,
                            luogoScatto,
                            descrizioneFotografia
                    );


                    // Recupera l'identificativo della fotografia
                    idFotografia = resultSet.getLong("IdFotografia");
                }
            }

            // 2 - deserializzazione oggetto DatiExifFotografia composto da Fotografia
            datiExifFotografia = datiExifFotografiaDAOPersistence.findByFotografia(
                    idFotografia,
                    connection
            );

            // Esegue il commit di entrambe le operazioni
            connection.commit();

        } catch (SQLException ex) {
            rollback(connection, ex);

            throw handleSQLException(
                    "Errore durante il recupero della fotografia.",
                    ex
            );

        } catch (RuntimeException ex) {
            rollback(connection, ex);
            throw ex;
        }

        // Setta il riferimento all'oggetto DatiExifFotografia composta da Fotografia
        fotografia.setDatiExifFotografia(
                datiExifFotografia.getData(),
                datiExifFotografia.getOrario(),
                datiExifFotografia.getModelloFotocamera(),
                datiExifFotografia.getDiaframma(),
                datiExifFotografia.getTempoPosa(),
                datiExifFotografia.getIso()
        );
        return fotografia;
    }
}


