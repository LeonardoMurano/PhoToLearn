package dao.interfacce.fotografoprofessionista;

import model.FotografoProfessionista;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface FotografoProfessionistaDAOPersistence {

    List<FotografoProfessionista> findProfessionistiConNotificheAttive(
            String emailAmatoriale,
            Connection connection,
            Map<String, FotografoProfessionista> nuoviProfili)
            throws SQLException;

    void aggiornaCache(List<FotografoProfessionista> fotografi);
}
