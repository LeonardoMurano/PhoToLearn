package dao.interfacce.database;

import model.FotografoAmatoriale;
import model.FotografoProfessionista;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface DatabaseFotografoAmatorialeDAOPersistence {

    FotografoAmatoriale recuperaFotografoAmatorialeByUsernameAPI(
            String username,
            Connection connection,
            List<FotografoAmatoriale> nuoviProfiliAmatoriali,
            Map<String, FotografoProfessionista> nuoviProfiliProfessionisti
    ) throws SQLException;

    void aggiornaCache(List<FotografoAmatoriale> nuoviProfili);
}
