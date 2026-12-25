package dao.database;

import dao.interfacce.MessaggioDAO;
import dao.interfacce.database.DatabaseMessaggioDAOPersistence;
import model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static model.Ruolo.FOTOGRAFOAMATORIALE;

public class DatabaseMessaggioDAO extends DatabaseAbstractDAO implements MessaggioDAO, DatabaseMessaggioDAOPersistence {


    @Override
    public List<Messaggio> recuperaMessaggi(
            FotografoAmatoriale fotografoAmatoriale,
            FotografoProfessionista fotografoProfessionista,
            Connection connection
    ) throws SQLException {

        List<Messaggio> messaggi = new ArrayList<>();

        String sql = "{CALL CercaMessaggiConversazione(?, ?)}";

        // 1 - Recupera i messaggi scambiati tra fotografoAmatoriale e fotografoProfessionista
        try (CallableStatement statement =
                     connection.prepareCall(sql)) {

            statement.setString(1, fotografoAmatoriale.getEmail());
            statement.setString(2, fotografoProfessionista.getEmail());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    int numeroMessaggio = resultSet.getInt("NumeroMessaggio");

                    Ruolo ruoloMittente = Ruolo.valueOf(resultSet.getString("RuoloMittente"));

                    String contenuto = resultSet.getString("Contenuto");

                    LocalDateTime dataInvio = resultSet.getTimestamp("DataInvio").toLocalDateTime();

                    // 2 - Determina chi è il mittente del messaggio i-esimo
                    UtenteRegistrato mittente = determinaMittenteMessaggio(
                            ruoloMittente,
                            fotografoAmatoriale,
                            fotografoProfessionista
                    );

                    // 3 - Ricostruisce Messaggio i-esimo deserializzato
                    Messaggio messaggio = new Messaggio(
                            numeroMessaggio,
                            mittente,
                            contenuto,
                            dataInvio
                    );

                    messaggi.add(messaggio);
                }
            }
        }

        // 4 - Restituisce lista di messaggi deserializzati
        return messaggi;
    }


    // Metodo che determina l'oggetto Model che rappresenta il mittente, a partire dal ruolo che possiede
    private UtenteRegistrato determinaMittenteMessaggio(
            Ruolo ruoloMittente,
            FotografoAmatoriale fotografoAmatoriale,
            FotografoProfessionista fotografoProfessionista
    ) {

        UtenteRegistrato mittente;

        if(ruoloMittente == FOTOGRAFOAMATORIALE) {
            mittente = fotografoAmatoriale;
        } else {
            mittente = fotografoProfessionista;
        }

        return mittente;
    }


    @Override
    public void registra(
            Messaggio messaggio,
            Conversazione conversazione
    ) {
        Objects.requireNonNull(messaggio);
        Objects.requireNonNull(conversazione);

        try (Connection connection = getConnection()) {

            registra(messaggio, conversazione, connection);

        } catch (SQLException ex) {
            throw handleSQLException(
                    "Impossibile registrare il nuovo messaggio.",
                    ex
            );
        }
    }


    @Override
    public void registra(
            Messaggio messaggio,
            Conversazione conversazione,
            Connection connection
    ) throws SQLException {

        Objects.requireNonNull(messaggio);
        Objects.requireNonNull(conversazione);
        Objects.requireNonNull(connection);

        Ruolo ruoloMittente = messaggio
                .getMittente()
                .getCredenziali()
                .getRuolo();

        String sql = "{CALL RegistraMessaggio(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement callableStatement = connection.prepareCall(sql)) {

            callableStatement.setString(1, conversazione.getMittente().getEmail());
            callableStatement.setString(2, conversazione.getDestinatario().getEmail());
            callableStatement.setInt(3, messaggio.getNumeroMessaggio());
            callableStatement.setString(4, ruoloMittente.name());
            callableStatement.setString(5, messaggio.getContenuto());
            callableStatement.setTimestamp(6, Timestamp.valueOf(messaggio.getDataOrarioInvio()));

            callableStatement.execute();
        }
    }
}
