package dao.interfacce.fotografia;

import model.Fotografia;
import model.FotografoProfessionista;

public interface FotografiaDAO {

    void registra(Fotografia fotografia, FotografoProfessionista fotografoProfessionista);

    void aggiorna(Fotografia fotografia, String nuovoLuogo, String nuovaDescrizione);

    void elimina(Fotografia fotografia);
}
