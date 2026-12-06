package dao;

import model.UtenteRegistrato;

import java.util.List;

public interface UtenteRegistratoDAO {

    //operazione che recupera gli utenti registrati per i quali un fotografo amatoriale ha attivato le notifiche
    public List<UtenteRegistrato> findProfessionistiConNotificheAttive(String emailAmatoriale);

    //operazione che verifica l'esistenza di un'entity serializzata con una determinata email
    public boolean existsByEmail(String email);
}
