package dao.interfacce.fotografoprofessionista;

import model.Credenziali;
import model.FotografoProfessionista;

public interface FotografoProfessionistaDAO {

    //operazione che restituisce un oggetto FotografoProfessionista, date le sue credenziali
    public FotografoProfessionista findByCredentials(Credenziali credenziali);

    //operazione che serializza un oggetto FotografoProfessionista rappresentante il profilo di un nuovo utente registrato al sistema
    public void registra(FotografoProfessionista profilo);
}
