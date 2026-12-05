package dao;

import model.Credenziali;
import model.FotografoAmatoriale;
import model.UtenteRegistrato;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class FotografoAmatorialeDAO extends AbstractDAO {

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    // metodo che restituisce un oggetto FotografoAmatoriale, date le sue credenziali
    public FotografoAmatoriale findByCredentials(Credenziali credenziali) throws SQLException {

        String sql = "{CALL CercaFotografoAmatoriale(?)}";

        String nome;
        String cognome;
        String email;
        LocalDate dataNascita;

        //recupera connessione al db e prepara la query da eseguire
        //try-with-resources: al termine del blocco try, invoca la chiusura di statement && connection
        try (Connection connection = getConnection();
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
                dataNascita = resultSet.getObject("DataNascita", LocalDate.class);
            }
        }

        // Recupera la lista dei fotografi professionisti per i quali il fotografo amatoriale ha attivato le notifiche
        UtenteRegistratoDAO utenteRegistratoDAO =
                new UtenteRegistratoDAO();

        List<UtenteRegistrato> listaProfessionisti =
                utenteRegistratoDAO.findProfessionistiConNotificheAttive(email);

        // Ricostruisce il profilo del fotografo amatoriale a partire dai dati recuperati dal database.
        return new FotografoAmatoriale(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                listaProfessionisti
        );
    }


    // metodo che serializza un oggetto FotografoAmatoriale rappresentante il profilo di un nuovo utente registrato al sistema
    public void registra(FotografoAmatoriale profilo) throws SQLException {

        String sql = "{CALL RegistraFotografoAmatoriale(?, ?, ?, ?, ?)}";

        CredenzialiDAO credenzialiDAO = new CredenzialiDAO();

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            try {
                // 1 - serializzazione oggetto Credenziali (delegata a metodo di CredenzialiDAO)
                credenzialiDAO.registra(profilo.getCredenziali(), connection);

                // 2 - serializzazione oggetto FotografoAmatoriale
                try (CallableStatement statement = connection.prepareCall(sql)) {

                    statement.setString(1, profilo.getEmail());
                    statement.setString(2, profilo.getNome());
                    statement.setString(3, profilo.getCognome());
                    statement.setObject(4, profilo.getDataNascita());
                    statement.setString(5, profilo.getCredenziali().getUsername());

                    statement.execute();
                }

                // esegue il commit di entrambe le operazioni di serializzazione
                connection.commit();

            } catch (SQLException | RuntimeException ex) {

                // Se la transazione non va a buon fine esegui il rollback
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    // Se il rollback fallisce, associamo la nuova eccezione sollevata
                    // all'eccezione originale ex come 'eccezione soppressa'
                    ex.addSuppressed(rollbackException);
                }

                throw ex;
            }
        }
    }
}
