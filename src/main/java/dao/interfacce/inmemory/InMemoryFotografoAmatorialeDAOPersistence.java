package dao.interfacce.inmemory;

import model.FotografoAmatoriale;

import java.util.List;

public interface InMemoryFotografoAmatorialeDAOPersistence {

    boolean existsByEmail(String email);

    FotografoAmatoriale findArchiviatoByEmail(String email);

    FotografoAmatoriale findByEmail(String email);

    List<FotografoAmatoriale> findAmatorialiConNotificheAttiveVerso(
            String emailProfessionista
    );
}
