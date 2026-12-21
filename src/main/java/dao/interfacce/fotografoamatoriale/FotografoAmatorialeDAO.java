package dao.interfacce.fotografoamatoriale;

import model.Credenziali;
import model.FotografoAmatoriale;

import java.util.List;

public interface FotografoAmatorialeDAO {

    // operazione che restituisce un oggetto FotografoAmatoriale, date le sue credenziali
    FotografoAmatoriale findByCredentials(Credenziali credenziali);

    // operazione che serializza un oggetto FotografoAmatoriale rappresentante il profilo di un nuovo utente registrato al sistema
    void registra(FotografoAmatoriale profilo);

    // operazione che serializza le modifiche apportate a un oggetto FotografoAmatoriale rappresentante il profilo di un utente registrato al sistema
    void aggiorna(FotografoAmatoriale profiloAggiornato);

    void attivaNotifiche(String emailAmatoriale, String emailProfessionista);

    void disattivaNotifiche(String emailAmatoriale, String emailProfessionista);

    List<FotografoAmatoriale> findAmatorialiConNotificheAttiveVerso(String emailProfessionista);
}
