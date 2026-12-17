package dao.filesystem;

import dao.interfacce.fotografia.FotografiaDAO;
import dao.interfacce.fotografia.FotografiaDAOPersistence;
import model.Fotografia;
import model.FotografoProfessionista;

import java.sql.Connection;
import java.util.List;

public class FileSystemFotografiaDAO implements FotografiaDAO, FotografiaDAOPersistence {

    //IMPLEMENTAZIONE STUB

    @Override
    public void registra(Fotografia fotografia, FotografoProfessionista fotografoProfessionista) {}

    public void aggiorna(Fotografia fotografia, String nuovoLuogo, String nuovaDescrizione){}

    public void elimina(Fotografia fotografia){}

    @Override
    public List<Fotografia> findByFotografo(String email, Connection connection){
        return null;
    }

    @Override
    public void confermaAssociazioniFotografie(){}

    public void annullaAssociazioniFotografie(){}
}
