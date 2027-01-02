package dao.database;

import dao.interfacce.database.DatabaseDatiExifFotografiaDAOPersistence;
import dao.interfacce.FotografiaDAO;
import dao.interfacce.database.DatabaseFotografiaDAOPersistence;
import exception.PersistenceException;
import model.DatiExifFotografia;
import model.Fotografia;
import model.FotografoProfessionista;

import java.sql.*;
import java.util.*;

public class DatabaseFotografiaDAO extends DatabaseAbstractDAO implements FotografiaDAO, DatabaseFotografiaDAOPersistence {

    /** E' previsto il recupero di DatiExifFotografia composta da Fotografia sempre all'interno di un'unica transazione:
     *  è sufficiente la cache di Fotografia per verificare se DatiExifFotografia è presente o meno in memoria.
     *  La cache serve per mantenere l'associazione Fotografia-idFotografia delle fotografie recuperate, dato che
     *  idFotografia è la chiave primaria di Fotografia nel database e non è modellato nella Model Fotografia.
     */
    private final Map<Fotografia, Long> identificativiFotografie =
            new IdentityHashMap<>();

    // Associazioni in attesa della conferma della transazione
    private final Map<Fotografia, Long> identificativiFotografieTemporanei =
            new IdentityHashMap<>();

    private final DatabaseDatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence;

    // Struttura temporanea per salvare durante il recupero l'associazione tra idFotografia e fotografia
    private record FotografiaConId(
            long idFotografia,
            Fotografia fotografia
    ) {}


    // Costruttore DatabaseFotografiaDAO
    public DatabaseFotografiaDAO(DatabaseDatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence) {
        super();
        this.datiExifFotografiaDAOPersistence = datiExifFotografiaDAOPersistence;
    }


    // Metodo che serializza un oggetto Fotografia associandolo al profilo dell'utente autenticato
    @Override
    public void registra(
            Fotografia fotografia,
            FotografoProfessionista profilo
    ) {

        long idFotografia;

        // Recupera connessione al db
        // Try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            // Imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            // Esegue la transazione di registrazione
            idFotografia = eseguiTransazioneRegistrazione(
                    connection,
                    fotografia,
                    profilo
            );

        } catch (SQLException ex) {
            throw handleSQLException("Errore nella gestione della connessione al database.", ex);
        }

        // Aggiunge l'associazione fotografia-idFotografia alla cache
        identificativiFotografie.put(
                fotografia,
                idFotografia
        );
    }


    // Metodo che coordina la transazione per la serializzazione di una nuova fotografia
    private long eseguiTransazioneRegistrazione(
            Connection connection,
            Fotografia fotografia,
            FotografoProfessionista profilo
    ) {

        long idFotografia;

        try {

            // 1 - Serializzazione dell'oggetto Fotografia
            idFotografia = insertFotografia(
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

        return idFotografia;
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


    // Metodo con responsabilità di recupero della lista di fotografie composte da un FotografoProfessionista
    @Override
    public List<Fotografia> findByFotografo(
            String email,
            Connection connection
    ) {
        // Verifica validità argomenti attuali
        Objects.requireNonNull(email);
        Objects.requireNonNull(connection);
        if (email.isBlank()) {
            throw new IllegalArgumentException("L'email del fotografo non può essere vuota.");
        }

        // Svuota la cache identificativiFotografieTemporanei
        annullaAssociazioniFotografie();


        // 1 - Recupero delle fotografie composte dal fotografo professionista
        List<FotografiaConId> fotografieConId = deserializzaFotografia(
                email,
                connection
        );

        // Inizializzazione lista contenente i riferimenti alle fotografie deserializzate
        List<Fotografia> fotografie = new ArrayList<>();

        // 2 - deserializzazione oggetto DatiExifFotografia composto da ogni Fotografia deserializzata
        for (FotografiaConId fotografiaConId : fotografieConId) {

            // deserializzazione oggetto DatiExifFotografia composto dalla fotografia deserializzata i-esima
            DatiExifFotografia datiExifFotografia = datiExifFotografiaDAOPersistence
                    .findByFotografia(
                            fotografiaConId.idFotografia(),
                            connection
                    );

            // Recupera dalla lista fotografiaConId il riferimento alla Fotografia deserializzata i-esima
            Fotografia fotografia = fotografiaConId.fotografia();

            // Setta il riferimento all'oggetto DatiExifFotografia composto dalla Fotografia deserializzata i-esima
            if (datiExifFotografia != null) {
                fotografia.setDatiExifFotografia(
                        datiExifFotografia.getData(),
                        datiExifFotografia.getOrario(),
                        datiExifFotografia.getModelloFotocamera(),
                        datiExifFotografia.getDiaframma(),
                        datiExifFotografia.getTempoPosa(),
                        datiExifFotografia.getIso(),
                        datiExifFotografia.getOrientamento()
                );
            }

            // Aggiunge l'oggetto Fotografia deserializzato completo alla lista di fotografie deserializzate
            fotografie.add(fotografia);

            // Aggiunge l'associazione fotografia-idFotografia alla cache temporanea
            // le entry di tale cache saranno trasferite nella cache principale solo dopo il commit
            identificativiFotografieTemporanei.put(
                    fotografia,
                    fotografiaConId.idFotografia()
            );
        }

        return fotografie;
    }


    @Override
    public void confermaAssociazioniFotografie() {

        identificativiFotografie.putAll(identificativiFotografieTemporanei);

        annullaAssociazioniFotografie();
    }


    @Override
    public void annullaAssociazioniFotografie() {

        identificativiFotografieTemporanei.clear();
    }


    // Metodo con responsabilità di deserializzazione fotografie di un fotografo professionista
    private List<FotografiaConId> deserializzaFotografia(
            String email,
            Connection connection)
    {
        String sql = "{CALL CercaFotografieFotografo(?, ?)}";

        List<FotografiaConId> fotografieConId = new ArrayList<>();

        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, email);
            statement.setInt(2, FotografoProfessionista.getNumeroMassimoFotografie());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    // Recupera l'id associato nel db alla fotografia
                    long idFotografia = resultSet.getLong("IdFotografia");

                    // Costruisce nuovo oggetto Fotografia
                    String nome = resultSet.getString("NomeFile");
                    byte[] contenuto = resultSet.getBytes("FileFotografia");
                    String luogoScatto = resultSet.getString("Luogo");
                    String descrizioneFotografia = resultSet.getString("DescrizioneFoto");

                    Fotografia fotografia = new Fotografia(
                            nome,
                            contenuto,
                            luogoScatto,
                            descrizioneFotografia
                    );

                    // Aggiunge alla lista di FotografiaConId l'ennupla (idFotografia, fotografia)
                    fotografieConId.add(new FotografiaConId(idFotografia, fotografia));
                }
            }

        } catch (SQLException ex) {
            throw handleSQLException(
                    "Errore durante il recupero delle fotografie del fotografo.",
                    ex
            );
        }

        return fotografieConId;
    }


    // Metodo con responsabilità di aggiornamento di un'istanza di Fotografia
    @Override
    public void aggiorna(
            Fotografia fotografia,
            String nuovoLuogo,
            String nuovaDescrizione
    ) {
        Objects.requireNonNull(fotografia);
        Objects.requireNonNull(nuovoLuogo);
        Objects.requireNonNull(nuovaDescrizione);

        // Recupera l'idFotografia associato all'oggetto Fotografia
        Long idFotografia = identificativiFotografie.get(fotografia);

        if (idFotografia == null) {
            throw new PersistenceException("Impossibile individuare l'identificativo della fotografia.");
        }

        try (Connection connection = getConnection();
             CallableStatement statement =
                     connection.prepareCall("{CALL AggiornaFotografia(?, ?, ?)}")) {

            statement.setLong(1, idFotografia);
            statement.setString(2, nuovoLuogo);
            statement.setString(3, nuovaDescrizione);

            statement.execute();

        } catch (SQLException ex) {
            throw handleSQLException("Errore durante l'aggiornamento della fotografia.", ex);
        }
    }


    // Metodo con responsabilità di eliminazione di un'istanza di Fotografia
    @Override
    public void elimina(Fotografia fotografia){

        /** Nel sistema Fotografia compone DatiExifFotografia: è necessario eliminare anch'esso.
         * Nel database, Fotografia e DatiExifFotografia sono uniti in un unico schema relazionale:
         * per eliminare DatiExifFotografia dal db è sufficiente eliminare l'istanza di Fotografia
         * in esso presente; non sono quindi previste chiamate a metodi di DatiExifFotografiaDAOPersistence.
         * Nel sistema, dopo l'esecuzione del metodo, viene rimosso l'unico riferimento all'oggetto Fotografia;
         * esso compone a sua volta DatiExifFotografia. Dunque, entrambi gli oggetti diventano irragiungibili
         * e vengono eliminati dal garbage collector.
         */

        String sql = "{CALL EliminaFotografia(?)}";

        Objects.requireNonNull(fotografia);

        // Recupera l'idFotografia associato all'oggetto Fotografia
        Long idFotografia = identificativiFotografie.get(fotografia);

        if (idFotografia == null) {
            throw new PersistenceException("Impossibile individuare l'identificativo della fotografia.");
        }

        try (Connection connection = getConnection()) {

            try (CallableStatement callableStatement =
                         connection.prepareCall(sql)) {

                callableStatement.setLong(1, idFotografia);

                // Rimuove la fotografia dal database
                callableStatement.execute();

                // Rimuove l'entry associata alla fotografia rimossa dalla cache identificativiFotografie
                identificativiFotografie.remove(fotografia);
            }

        } catch (SQLException ex) {

            throw handleSQLException("Errore durante l'eliminazione della fotografia.", ex);
        }
    }
}
