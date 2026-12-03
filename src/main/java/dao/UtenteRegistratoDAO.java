package dao;

import model.UtenteRegistrato;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UtenteRegistratoDAO extends AbstractDAO {

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    // Recupera gli utenti registrati per i quali un fotografo amatoriale ha attivato le notifiche
    public List<UtenteRegistrato> findProfessionistiConNotificheAttive(String emailAmatoriale) throws SQLException {

        String sql = "{CALL CercaProfessionistiConNotificheAttive(?)}";

        List<UtenteRegistrato> listaUtenti = new ArrayList<>();

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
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
                                    resultSet.getString("Email"),
                                    resultSet.getObject("DataNascita", LocalDate.class)
                            )
                    );
                }
            }
        }

        //restituisci listaUtenti (eventualmente vuota, se il resultSet non contiene ennuple)
        return listaUtenti;
    }


    //metodo che verifica l'esistenza di un'entity serializzata con una determinata email
    public boolean existsByEmail(String email) throws SQLException {

        String query = "{CALL VerificaEsistenzaEmail(?, ?)}";

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
             CallableStatement statement = connection.prepareCall(query)) {

            statement.setString(1, email);
            statement.registerOutParameter(2, Types.BOOLEAN);

            //esegue la query (viene ritornato un booleano invece che un ResultSet)
            statement.execute();

            //ritorna TRUE se esiste entity serializzata con email specificata, FALSE altrimenti
            return statement.getBoolean(2);
        }
    }
}
