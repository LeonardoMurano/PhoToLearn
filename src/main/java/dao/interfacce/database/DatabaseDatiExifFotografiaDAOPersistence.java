package dao.interfacce.database;

import model.DatiExifFotografia;

import java.sql.Connection;

public interface DatabaseDatiExifFotografiaDAOPersistence {

    void registra(DatiExifFotografia datiExifFotografia, long idFotografia, Connection connection);

    DatiExifFotografia findByFotografia(long idFotografia, Connection connection);
}
