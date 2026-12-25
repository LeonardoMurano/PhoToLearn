package dao.interfacce.inmemory;

import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;

import java.util.List;

public interface InMemoryMessaggioDAOPersistence {

    Messaggio registraERecuperaArchiviato(
            Messaggio messaggio,
            FotografoAmatoriale amatorialeArchiviato,
            FotografoProfessionista professionistaArchiviato
    );

    List<Messaggio> recuperaMessaggi(
            FotografoAmatoriale amatoriale,
            FotografoProfessionista professionista
    );
}
