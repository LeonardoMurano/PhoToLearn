package dao.interfacce.fotografoprofessionista;

import model.Credenziali;
import model.FotografoProfessionista;

import java.util.List;

public interface FotografoProfessionistaDAO {

    // operazione che restituisce un oggetto FotografoProfessionista, date le sue credenziali
    FotografoProfessionista findByCredentials(Credenziali credenziali);

    // operazione che serializza un oggetto FotografoProfessionista rappresentante il profilo di un nuovo utente registrato al sistema
    void registra(FotografoProfessionista profilo);

    // operazione che serializza le modifiche apportate a un oggetto FotografoAmatoriale rappresentante il profilo di un utente registrato al sistema
    void aggiorna(FotografoProfessionista profiloAggiornato);

    // operazione che restituisce una pagina di oggetti FotografoProfessionista
    List<FotografoProfessionista> findPagina(int numeroPagina, int dimensionePagina);
}
