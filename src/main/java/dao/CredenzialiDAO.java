package dao;

import model.Credenziali;
import model.Ruolo;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CredenzialiDAO extends AbstractDAO {

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    //metodo che restituisce un oggetto Credenziali, dato un nomeUtente
    public Credenziali findByUsername(String nomeUtente) throws SQLException {

        String sql = "{CALL CercaCredenziali(?)}";

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, nomeUtente);

            //esegue la query
            //try-with-resources: al termine del blocco try, invoca la chiusura di resultSet
            try (ResultSet resultSet = statement.executeQuery()) {

                //se il resultSet contiene un elemento, restituisci un nuovo oggetto Credenziali
                if (resultSet.next()) {
                    return new Credenziali(
                                    resultSet.getString("NomeUtente"),
                                    resultSet.getString("Password"),
                                    Ruolo.valueOf(resultSet.getString("Ruolo"))
                    );
                }

                //altrimenti, restituisci null
                return null;
            }
        }
    }
}
