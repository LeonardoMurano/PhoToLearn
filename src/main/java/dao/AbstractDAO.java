package dao;

import database.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

//Base per tutte le DAO: espone getConnection() e implementa il costruttore senza parametri.
//Le sottoclassi implementano i metodi richiesti per serializzare/deserializzare entities del tipo di cui sono responsabili
public abstract class AbstractDAO {

    protected final ConnectionFactory connectionFactory;

    // Costruttore classe AbstractDAO
    protected AbstractDAO() {
        this.connectionFactory = ConnectionFactory.getInstance();
    }

    // Recupera una connessione al database
    protected Connection getConnection() throws SQLException {
        return connectionFactory.getConnection();
    }
}
