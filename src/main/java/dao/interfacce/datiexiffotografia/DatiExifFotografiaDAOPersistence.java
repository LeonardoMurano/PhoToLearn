package dao.interfacce.datiexiffotografia;

import model.DatiExifFotografia;

import java.sql.Connection;

public interface DatiExifFotografiaDAOPersistence {

    void registra(DatiExifFotografia datiExifFotografia, long idFotografia, Connection connection);

    DatiExifFotografia findByFotografia(long idFotografia, Connection connection);
}
