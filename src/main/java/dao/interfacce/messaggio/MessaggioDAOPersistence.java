package dao.interfacce.messaggio;

import model.Conversazione;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface MessaggioDAOPersistence {

    List<Messaggio> recuperaMessaggi(
            FotografoAmatoriale fotografoAmatoriale,
            FotografoProfessionista fotografoProfessionista,
            Connection connection
    ) throws SQLException;

    void registra(
            Messaggio messaggio,
            Conversazione conversazione,
            Connection connection
    ) throws SQLException;
}
