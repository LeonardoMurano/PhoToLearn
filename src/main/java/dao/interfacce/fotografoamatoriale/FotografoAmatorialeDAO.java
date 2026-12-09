package dao.interfacce.fotografoamatoriale;

import model.Credenziali;
import model.FotografoAmatoriale;

public interface FotografoAmatorialeDAO {

    //operazione che restituisce un oggetto FotografoAmatoriale, date le sue credenziali
    public FotografoAmatoriale findByCredentials(Credenziali credenziali);

    //operazione che serializza un oggetto FotografoAmatoriale rappresentante il profilo di un nuovo utente registrato al sistema
    public void registra(FotografoAmatoriale profilo);
}
