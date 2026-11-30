package dao;

import database.ConnectionFactory;
import model.Credenziali;
import model.FotografoProfessionista;
import model.Tematica;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class FotografoProfessionistaDAO {

    private final ConnectionFactory connectionFactory;

    //costruttore FotografoProfessionistaDAO
    public FotografoProfessionistaDAO() {
        this.connectionFactory = ConnectionFactory.getInstance();
    }

    // metodo che restituisce un oggetto FotografoProfessionista, date le sue credenziali
    public FotografoProfessionista findByCredentials(Credenziali credenziali) throws SQLException {

        String sql = "{CALL CercaFotografoProfessionista(?)}";

        String nome;
        String cognome;
        String email;
        String dataNascita;
        String descrizioneProfilo;

        Set<Tematica> tematiche = new HashSet<>(); /* l'utilizzo di Set impedisce strutturalmente che una tematica si ripeta più volte */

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

                //altrimenti, memorizza gli attributi in comune a tutte le ennuple del resultSet
                nome = resultSet.getString("Nome");
                cognome = resultSet.getString("Cognome");
                email = resultSet.getString("Email");
                dataNascita = resultSet.getString("DataNascita");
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

        // restituisce un nuovo oggetto FotografoProfessionista, contenente:
        // - attributi propri del fotografo professionista;
        // - riferimento all'oggetto Credenziali composto da FotografoProfessionista;
        // - set di tematiche trattate dal fotografo professionista.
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
}
