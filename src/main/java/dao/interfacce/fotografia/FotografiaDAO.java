package dao.interfacce.fotografia;

import model.Fotografia;
import model.FotografoProfessionista;

import java.util.List;

public interface FotografiaDAO {

    void registra(Fotografia fotografia, FotografoProfessionista fotografoProfessionista);

    Fotografia findByFotografo(FotografoProfessionista fotografoProfessionista, int indice);
}
