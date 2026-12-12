package dao.database;

import database.ConnectionFactory;
import exception.PersistenceException;

import java.sql.Connection;
import java.sql.SQLException;

//Base per tutte le database-DAO: espone getConnection() e implementa il costruttore senza parametri.
//Le sottoclassi implementano i metodi richiesti per serializzare/deserializzare entities del tipo di cui sono responsabili
public abstract class DatabaseAbstractDAO {

    protected final ConnectionFactory connectionFactory;

    // Costruttore classe AbstractDAO
    protected DatabaseAbstractDAO() {
        this.connectionFactory = ConnectionFactory.getInstance();
    }

    // Recupera una connessione al database
    protected Connection getConnection() {
        try {
            return connectionFactory.getConnection();
        }catch (SQLException ex){
            throw handleSQLException("Impossibile stabilire una connessione al database.", ex);
        }
    }

    // Esegue il rollback sulla connessione su cui è invocata
    // Utilizzabile dai metodi delle sottoclassi che gestiscono transazioni esplicite
    protected void rollback(Connection connection, Exception ex) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            // Se il rollback fallisce, associa la nuova eccezione sollevata
            // all'eccezione originale ex come 'eccezione soppressa'
            ex.addSuppressed(rollbackException);
        }
    }

    // Converte SQLException in PersistenceException, incapsulando al suo interno la SQLException
    protected PersistenceException handleSQLException(
            String message,
            SQLException exception) {

        return new PersistenceException(message, exception);
    }
}
