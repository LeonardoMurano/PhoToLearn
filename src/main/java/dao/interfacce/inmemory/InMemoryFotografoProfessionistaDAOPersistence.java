package dao.interfacce.inmemory;

import model.FotografoProfessionista;

public interface InMemoryFotografoProfessionistaDAOPersistence {

    boolean existsByEmail(String email);

    FotografoProfessionista findArchiviatoByEmail(String email);

    FotografoProfessionista findByEmail(String email);
}
