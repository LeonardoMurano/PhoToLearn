package model;

import java.util.ArrayList;
import java.util.List;

public class FotografoAmatoriale extends UtenteRegistrato{

    private List<FotografoProfessionista> listaFotProNotificheAttive;

    //costruttore FotografoAmatoriale con listaFotProNotificheAttive impostato a NULL
    public FotografoAmatoriale(String nome, String cognome, String email, String dataNascita, Credenziali credenziali){
        super(nome, cognome, email, dataNascita, credenziali);
        this.listaFotProNotificheAttive = null;
    }
}
