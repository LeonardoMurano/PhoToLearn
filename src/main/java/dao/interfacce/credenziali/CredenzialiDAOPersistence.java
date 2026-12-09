package dao.interfacce.credenziali;

import model.Credenziali;

import java.sql.Connection;
import java.sql.SQLException;

//Interfaccia che espone le operazioni di un'istanza concreta di CredenzialiDAO invocabili da altri oggetti DAO
public interface CredenzialiDAOPersistence {

    public void registra(Credenziali credenziali, Connection connection) throws SQLException;

    public void aggiornaCache(Credenziali credenziali);
}
