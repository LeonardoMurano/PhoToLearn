package dao.interfacce.utenteregistrato;

import model.UtenteRegistrato;

import java.util.List;

public interface UtenteRegistratoDAOPersistence {

    public List<UtenteRegistrato> findProfessionistiConNotificheAttive(String emailAmatoriale);
}
