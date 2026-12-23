package dao.interfacce.conversazione;

import model.Conversazione;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;

import java.util.List;

public interface ConversazioneDAO {

    Conversazione findByPartecipanti(
            FotografoAmatoriale fotografoAmatoriale,
            FotografoProfessionista fotografoProfessionista
    );

    void registraConPrimoMessaggio(
            Conversazione conversazione,
            Messaggio primoMessaggio
    );

    List<Conversazione> findByFotografoProfessionista(
            FotografoProfessionista fotografoProfessionista
    );
}
