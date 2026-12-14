package dao.filesystem;

import dao.interfacce.fotografia.FotografiaDAO;
import model.Fotografia;
import model.FotografoProfessionista;

public class FileSystemFotografiaDAO implements FotografiaDAO {

    //IMPLEMENTAZIONE STUB

    @Override
    public void registra(Fotografia fotografia, FotografoProfessionista fotografoProfessionista) {}

    @Override
    public Fotografia findByFotografo(FotografoProfessionista fotografoProfessionista, int indice){
        return null;
    }
}
