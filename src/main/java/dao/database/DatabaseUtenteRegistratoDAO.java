package dao.database;

import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAOPersistence;
import model.UtenteRegistrato;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseUtenteRegistratoDAO extends DatabaseAbstractDAO implements UtenteRegistratoDAO, UtenteRegistratoDAOPersistence {

    // cache delle liste di utenti registrati per i quali un fotografo amatoriale possiede notifiche attive, indicizzate per emailAmatoriale
    private final Map<String, List<UtenteRegistrato>> cache = new HashMap<>();

    //il compilatore genera un costruttore senza parametri che richiama implicitamente super()

    // metodo che recupera gli utenti registrati per i quali un fotografo amatoriale ha attivato le notifiche
    @Override
    public List<UtenteRegistrato> findProfessionistiConNotificheAttive(String emailAmatoriale) {

        // verifica se la lista di utenti registrati per i quali un fotografo amatoriale
        // possiede notifiche attive è già presente in memoria
        List<UtenteRegistrato> listaUtenti = cache.get(emailAmatoriale);
        if (listaUtenti != null) {
            return listaUtenti;
        }

        String sql = "{CALL CercaProfessionistiConNotificheAttive(?)}";

        listaUtenti = new ArrayList<>();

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
        }catch (SQLException ex){
            throw handleSQLException(
                    "Impossibile recuperare la lista di fotografi professionisti per i quali il fotografo amatoriale possiede notifiche attive.",
                    ex
            );
        }

        // Inserisce in cache la lista di utenti per i quali un fotografo amatoriale possiede notifiche attive
        // eventualmente vuota, se il resultSet
        cache.put(emailAmatoriale, listaUtenti);

        //restituisci listaUtenti (eventualmente vuota, se il resultSet non contiene ennuple)
        return listaUtenti;
    }


    //metodo che verifica l'esistenza di una entity serializzata con una determinata email
    @Override
    public boolean existsByEmail(String email) {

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
        }catch (SQLException ex){
            throw handleSQLException("Impossibile verificare la disponibilità dell'email.", ex);
        }
    }
}
