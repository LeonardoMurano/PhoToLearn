package dao.database;

import dao.interfacce.conversazione.ConversazioneDAO;
import dao.interfacce.messaggio.MessaggioDAOPersistence;
import model.Conversazione;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DatabaseConversazioneDAO extends DatabaseAbstractDAO implements ConversazioneDAO {

    private record ChiaveConversazione(
            String emailAmatoriale,
            String emailProfessionista
    ) {
    }

    private final Map<ChiaveConversazione, Conversazione> cache = new HashMap<>();

    private final MessaggioDAOPersistence messaggioDAOPersistence;


    public DatabaseConversazioneDAO(
            MessaggioDAOPersistence messaggioDAOPersistence
    ) {
        super();
        this.messaggioDAOPersistence = messaggioDAOPersistence;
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
}
