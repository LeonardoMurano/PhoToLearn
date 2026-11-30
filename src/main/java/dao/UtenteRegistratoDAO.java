package dao;

import database.ConnectionFactory;
import model.UtenteRegistrato;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UtenteRegistratoDAO {

    private final ConnectionFactory connectionFactory;

    //costruttore UtenteRegistratoDAO
    public UtenteRegistratoDAO() {
        this.connectionFactory = ConnectionFactory.getInstance();
    }

    // Recupera gli utenti registrati per i quali un fotografo amatoriale ha attivato le notifiche
    public List<UtenteRegistrato> findProfessionistiConNotificheAttive(String emailAmatoriale) throws SQLException {

        String sql = "{CALL CercaProfessionistiConNotificheAttive(?)}";

        List<UtenteRegistrato> listaUtenti = new ArrayList<>();

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = connectionFactory.getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, emailAmatoriale);

            //esegue la query
            //try-with-resources: al termine del blocco try, invoca la chiusura di resultSet
            try (ResultSet resultSet = statement.executeQuery()) {

                //per ogni ennupla appartenente al resultSet:
                while (resultSet.next()) {

                    //aggiungi a listaUtenti la ennupla i-esima appartenente al resultSet
                    listaUtenti.add(
                            new UtenteRegistrato(
                                    resultSet.getString("Nome"),
                                    resultSet.getString("Cognome"),
                                    resultSet.getString("Email")
                            )
                    );
                }
            }
        }

        //restituisci listaUtenti (eventualmente vuota, se il resultSet non contiene ennuple)
        return listaUtenti;
    }
}
