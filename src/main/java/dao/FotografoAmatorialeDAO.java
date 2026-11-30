package dao;

import database.ConnectionFactory;
import model.Credenziali;
import model.FotografoAmatoriale;
import model.UtenteRegistrato;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FotografoAmatorialeDAO {

    private final ConnectionFactory connectionFactory;

    //costruttore FotografoAmatorialeDAO
    public FotografoAmatorialeDAO() {
        this.connectionFactory = ConnectionFactory.getInstance();
    }

    // metodo che restituisce un oggetto FotografoAmatoriale, date le sue credenziali
    public FotografoAmatoriale findByCredentials(Credenziali credenziali) throws SQLException {

        String sql = "{CALL CercaFotografoAmatoriale(?)}";

        String nome;
        String cognome;
        String email;
        String dataNascita;

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = connectionFactory.getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setString(1, credenziali.getUsername());

            //esegue la query
            //try-with-resources: al termine del blocco try, invoca la chiusura di resultSet
            try (ResultSet resultSet = statement.executeQuery()) {

                //se il resultSet è vuoto, restituisci null
                if (!resultSet.next()) {
                    return null;
                }

                //altrimenti, memorizza il contenuto del resultSet
                nome = resultSet.getString("Nome");
                cognome = resultSet.getString("Cognome");
                email = resultSet.getString("Email");
                dataNascita = resultSet.getString("DataNascita");
            }
        }

        // Recupera la lista dei fotografi professionisti per i quali il fotografo amatoriale ha attivato le notifiche
        UtenteRegistratoDAO utenteRegistratoDAO =
                new UtenteRegistratoDAO();

        List<UtenteRegistrato> listaProfessionisti =
                utenteRegistratoDAO.findProfessionistiConNotificheAttive(email);

        // restituisce un nuovo oggetto FotografoAmatoriale, contenente:
        // - attributi propri del fotografo amatoriale;
        // - riferimento all'oggetto Credenziali composto da FotografoAmatoriale;
        // - lista di riferimenti agli oggetti UtenteRegistrato rispetto ai quali il FotografoAmatoriale possiede notifiche attive.
        return new FotografoAmatoriale(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                listaProfessionisti
        );
    }
}
