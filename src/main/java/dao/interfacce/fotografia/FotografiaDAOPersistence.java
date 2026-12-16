package dao.interfacce.fotografia;

import model.Fotografia;

import java.sql.Connection;
import java.util.List;

public interface FotografiaDAOPersistence {

    List<Fotografia> findByFotografo(String email, Connection connection);

    void confermaAssociazioniFotografie();

    void annullaAssociazioniFotografie();
}
