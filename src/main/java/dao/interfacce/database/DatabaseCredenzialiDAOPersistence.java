package dao.interfacce.database;

import model.Credenziali;

import java.sql.Connection;
import java.sql.SQLException;

//Interfaccia che espone le operazioni di un'istanza concreta di CredenzialiDAO invocabili da altri oggetti DAO
public interface DatabaseCredenzialiDAOPersistence {

    void registra(Credenziali credenziali, Connection connection) throws SQLException;

    void aggiornaPassword(Credenziali credenziali, Connection connection) throws SQLException;

    Credenziali getCredenzialiPasswordHidden(String username, Connection connection) throws SQLException;

    void aggiornaCache(Credenziali credenziali);
}
