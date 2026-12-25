package dao.interfacce.database;

import model.Fotografia;

import java.sql.Connection;
import java.util.List;

public interface DatabaseFotografiaDAOPersistence {

    List<Fotografia> findByFotografo(String email, Connection connection);

    void confermaAssociazioniFotografie();

    void annullaAssociazioniFotografie();
}
