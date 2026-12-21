package dao.database;

import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;

import java.sql.*;

public class DatabaseUtenteRegistratoDAO extends DatabaseAbstractDAO implements UtenteRegistratoDAO {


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
