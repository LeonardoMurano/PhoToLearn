package dao.database;

import dao.interfacce.ConversazioneDAO;
import dao.interfacce.database.DatabaseFotografoAmatorialeDAOPersistence;
import dao.interfacce.database.DatabaseFotografoProfessionistaDAOPersistence;
import dao.interfacce.database.DatabaseMessaggioDAOPersistence;
import model.Conversazione;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class DatabaseConversazioneDAO extends DatabaseAbstractDAO implements ConversazioneDAO {

    private record ChiaveConversazione(
            String emailAmatoriale,
            String emailProfessionista
    ) {
    }

    private final Map<ChiaveConversazione, Conversazione> cache = new HashMap<>();

    private final DatabaseMessaggioDAOPersistence messaggioDAOPersistence;
    private final DatabaseFotografoAmatorialeDAOPersistence fotografoAmatorialeDAOPersistence;
    private final DatabaseFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence;


    public DatabaseConversazioneDAO(
            DatabaseMessaggioDAOPersistence messaggioDAOPersistence,
            DatabaseFotografoAmatorialeDAOPersistence fotografoAmatorialeDAOPersistence,
            DatabaseFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence
    ) {
        super();
        this.messaggioDAOPersistence = messaggioDAOPersistence;
        this.fotografoAmatorialeDAOPersistence = fotografoAmatorialeDAOPersistence;
        this.fotografoProfessionistaDAOPersistence = fotografoProfessionistaDAOPersistence;
    }


    @Override
    public Conversazione findByPartecipanti(
            FotografoAmatoriale fotografoAmatoriale,
            FotografoProfessionista fotografoProfessionista
    ) {
        Objects.requireNonNull(fotografoAmatoriale);
        Objects.requireNonNull(fotografoProfessionista);

        ChiaveConversazione chiave = new ChiaveConversazione(
                fotografoAmatoriale.getEmail(),
                fotografoProfessionista.getEmail()
        );

        // 1 - Verifica se la Conversazione richiesta è presente in cache
        Conversazione conversazione = cache.get(chiave);

        if (conversazione != null) {
            return conversazione;
        }

        // 2 - Se non presente in cache, deserializza la Conversazione richiesta dal db
        try (Connection connection = getConnection()) {

            conversazione = recuperaConversazione(
                    fotografoAmatoriale,
                    fotografoProfessionista,
                    connection
            );

        } catch (SQLException ex) {
            throw handleSQLException(
                    "Impossibile recuperare la conversazione richiesta.",
                    ex
            );
        }

        // 3 - Inserisce la conversazione deserializzata in cache
        if (conversazione != null) {
            cache.put(chiave, conversazione);
        }

        return conversazione;
    }


    private Conversazione recuperaConversazione(
            FotografoAmatoriale fotografoAmatoriale,
            FotografoProfessionista fotografoProfessionista,
            Connection connection
    ) throws SQLException {

        String sql = "{CALL CercaConversazione(?, ?)}";

        LocalDateTime dataCreazione;

        // 1 - Deserializza le informazioni inerenti la Conversazione
        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, fotografoAmatoriale.getEmail());
            statement.setString(2, fotografoProfessionista.getEmail());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    return null;
                }

                dataCreazione = resultSet.getTimestamp("DataCreazione").toLocalDateTime();
            }
        }

        // 2 - Deserializza gli oggetti di Messaggio composti da Conversazione
        List<Messaggio> messaggi = messaggioDAOPersistence.recuperaMessaggi(
                fotografoAmatoriale,
                fotografoProfessionista,
                connection
        );

        // 3 - Restituisce oggetto Conversazione deserializzato
        return new Conversazione(
                fotografoAmatoriale,
                fotografoProfessionista,
                dataCreazione,
                messaggi
        );
    }


    @Override
    public void registraConPrimoMessaggio(
            Conversazione conversazione,
            Messaggio primoMessaggio
    ) {
        Objects.requireNonNull(conversazione);
        Objects.requireNonNull(primoMessaggio);

        try (Connection connection = getConnection()) {

            connection.setAutoCommit(false);

            eseguiTransazioneRegistra(
                    conversazione,
                    primoMessaggio,
                    connection
            );

        } catch (SQLException ex) {

            throw handleSQLException(
                    "Impossibile registrare la nuova conversazione.",
                    ex
            );
        }
    }


    private void eseguiTransazioneRegistra (
        Conversazione conversazione,
        Messaggio primoMessaggio,
        Connection connection
    ){
        String sql = "{CALL RegistraConversazione(?, ?, ?)}";

        // 1 - Serializza la nuova conversazione
        try (CallableStatement callableStatement = connection.prepareCall(sql)) {

                callableStatement.setString(1, conversazione.getMittente().getEmail());
                callableStatement.setString(2, conversazione.getDestinatario().getEmail());
                callableStatement.setTimestamp(3, Timestamp.valueOf(
                        conversazione.getDataOrarioCreazione())
                );

                callableStatement.execute();

            // 2 - Serializza il primo messaggio appartenente alla Conversazione
            messaggioDAOPersistence.registra(
                    primoMessaggio,
                    conversazione,
                    connection
            );

            // 3 - Conferma entrambe le operazioni
            connection.commit();

            // 4 - Aggiorna la cache
            ChiaveConversazione chiave = new ChiaveConversazione(
                    conversazione.getMittente().getEmail(),
                    conversazione.getDestinatario().getEmail()
            );

            cache.put(chiave, conversazione);

        } catch(SQLException ex){

            rollback(connection, ex);

            throw handleSQLException(
                    "Impossibile registrare la nuova conversazione.",
                    ex
            );

        } catch(RuntimeException ex){

            rollback(connection, ex);

            throw ex;
        }
    }


    @Override
    public List<Conversazione> findByFotografoProfessionista(
            FotografoProfessionista fotografoProfessionista
    ) {

        Objects.requireNonNull(fotografoProfessionista);

        List<FotografoAmatoriale> nuoviProfiliAmatoriali = new ArrayList<>();
        Map<String, FotografoProfessionista> nuoviProfiliProfessionisti = new HashMap<>();
        Map<ChiaveConversazione, Conversazione> nuoveConversazioni = new HashMap<>();

        try (Connection connection = getConnection()) {

            connection.setAutoCommit(false);

            List<Conversazione> conversazioni =
                    eseguiTransazioneFindByFotografoProfessionista(
                            fotografoProfessionista,
                            connection,
                            nuoviProfiliAmatoriali,
                            nuoviProfiliProfessionisti,
                            nuoveConversazioni
                    );

            // Aggiornamento differito delle cache dopo il commit
            fotografoAmatorialeDAOPersistence.aggiornaCache(
                    nuoviProfiliAmatoriali
            );

            fotografoProfessionistaDAOPersistence.aggiornaCache(
                    new ArrayList<>(nuoviProfiliProfessionisti.values())
            );

            cache.putAll(nuoveConversazioni);

            return conversazioni;

        } catch (SQLException ex) {
            throw handleSQLException("Errore nella gestione della connessione al database", ex);
        }
    }


    private List<Conversazione> eseguiTransazioneFindByFotografoProfessionista(
            FotografoProfessionista fotografoProfessionista,
            Connection connection,
            List<FotografoAmatoriale> nuoviProfiliAmatoriali,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti,
            Map<ChiaveConversazione, Conversazione> nuoveConversazioni
    ) throws SQLException {

        List<Conversazione> conversazioni = new ArrayList<>();
        String sql = "{CALL CercaConversazioniFotografoProfessionista(?)}";

        // 1 - Recupera le Conversazioni già esistenti in cui FotografoProfessionista partecipa
        try (CallableStatement callableStatement = connection.prepareCall(sql)) {

            callableStatement.setString(1, fotografoProfessionista.getEmail());

            try (ResultSet resultSet = callableStatement.executeQuery()) {

                // 2 - Per ogni Conversazione, recupera il FotografoAmatoriale che vi partecipa
                while (resultSet.next()) {

                    String usernameAmatoriale = resultSet.getString("NomeUtente");

                    LocalDateTime dataCreazione = resultSet.getTimestamp(
                            "DataCreazione").toLocalDateTime();


                    FotografoAmatoriale amatoriale =
                            fotografoAmatorialeDAOPersistence
                                    .recuperaFotografoAmatorialeByUsernameAPI(
                                            usernameAmatoriale,
                                            connection,
                                            nuoviProfiliAmatoriali,
                                            nuoviProfiliProfessionisti
                                    );

                    ChiaveConversazione chiave = new ChiaveConversazione(
                            amatoriale.getEmail(),
                            fotografoProfessionista.getEmail()
                    );

                    // 3 - Verifica se la conversazione è già presente nella cache
                    Conversazione conversazione = cache.get(chiave);

                    if (conversazione == null) {

                        // 3a - Se non presente, recupera i messaggi della conversazione
                        List<Messaggio> messaggi =
                                messaggioDAOPersistence.recuperaMessaggi(
                                        amatoriale,
                                        fotografoProfessionista,
                                        connection
                                );

                        conversazione = new Conversazione(
                                amatoriale,
                                fotografoProfessionista,
                                dataCreazione,
                                messaggi
                        );

                        nuoveConversazioni.put(chiave, conversazione);
                    }

                    // 3b - Aggiunge la Conversazione alla lista di nuove conversazioni recuperate
                    conversazioni.add(conversazione);
                }
            }

            // 4 - Conferma la transazione
            connection.commit();

            // 5 - Restituisce la lista di nuove conversazioni
            return conversazioni;

        } catch(SQLException ex){

            rollback(connection, ex);

            throw handleSQLException(
                    "Impossibile recuperare le conversazioni.",
                    ex
            );

        } catch(RuntimeException ex){

            rollback(connection, ex);

            throw ex;
        }
    }
}
