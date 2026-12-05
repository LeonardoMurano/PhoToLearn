package dao;

import model.Credenziali;
import model.FotografoProfessionista;
import model.Tematica;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class FotografoProfessionistaDAO extends AbstractDAO {

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    // metodo che restituisce un oggetto FotografoProfessionista, date le sue credenziali
    public FotografoProfessionista findByCredentials(Credenziali credenziali) throws SQLException {

        String sql = "{CALL CercaFotografoProfessionista(?)}";

        String nome;
        String cognome;
        String email;
        LocalDate dataNascita;
        String descrizioneProfilo;

        Set<Tematica> tematiche = new HashSet<>(); /* l'utilizzo di Set impedisce strutturalmente che una tematica si ripeta più volte */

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

                //altrimenti, memorizza gli attributi in comune a tutte le ennuple del resultSet
                nome = resultSet.getString("Nome");
                cognome = resultSet.getString("Cognome");
                email = resultSet.getString("Email");
                dataNascita = resultSet.getObject("DataNascita", LocalDate.class);
                descrizioneProfilo = resultSet.getString("DescrizioneProfilo");

                //memorizza i valori dell'attributo NomeTematica, diversi in ogni ennupla del resultSet
                do {
                    String nomeTematica = resultSet.getString("NomeTematica");

                    //l'if serve a gestire il caso in cui un FotografoProfessionista non possiede nessuna tematica associata
                    if (nomeTematica != null) {
                        try {
                            //aggiunge la tematica i-esima al Set tematiche, dopo averla mappata nell'enum Tematiche
                            tematiche.add(Tematica.valueOf(nomeTematica));
                        } catch (IllegalArgumentException ex) {
                            //gestione inconsistenza tra tematiche serializzate e tematiche previste dall'enum Tematiche
                            throw new IllegalStateException("Tematica non riconosciuta nel database: " + nomeTematica, ex);
                        }
                    }
                } while (resultSet.next());
            }
        }

        // Ricostruisce il profilo del fotografo professionista a partire dai dati recuperati dal database.
        return new FotografoProfessionista(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                descrizioneProfilo,
                tematiche
        );
    }


    // metodo che serializza un oggetto FotografoProfessionista rappresentante il profilo di un nuovo utente registrato al sistema
    public void registra(FotografoProfessionista profilo) throws SQLException {

        String sql = "{CALL RegistraFotografoProfessionista(?, ?, ?, ?, ?, ?)}";

        CredenzialiDAO credenzialiDAO = new CredenzialiDAO();

        //recupera connessione al db
        //try-with-resources: al termine del blocco try, invoca la chiusura di connection
        try (Connection connection = getConnection()) {

            //imposta la proprietà di autocommit della connessione al db recuperata a false
            connection.setAutoCommit(false);

            try {
                // 1 - serializzazione oggetto Credenziali (delegata a metodo di CredenzialiDAO)
                credenzialiDAO.registra(profilo.getCredenziali(), connection);

                // 2 - serializzazione oggetto FotografoProfessionista
                try (CallableStatement statement = connection.prepareCall(sql)) {

                    statement.setString(1, profilo.getEmail());
                    statement.setString(2, profilo.getNome());
                    statement.setString(3, profilo.getCognome());
                    statement.setObject(4, profilo.getDataNascita());
                    statement.setString(5, profilo.getDescrizioneProfilo());
                    statement.setString(6, profilo.getCredenziali().getUsername());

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
