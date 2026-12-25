package dao.interfacce.inmemory;

import model.DatiExifFotografia;

public interface InMemoryDatiExifFotografiaDAOPersistence {

    void registra(DatiExifFotografia datiExifFotografia, long idFotografia);

    DatiExifFotografia findByFotografia(long idFotografia);

    void elimina(long idFotografia);
}
