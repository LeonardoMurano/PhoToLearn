package model;

import java.util.ArrayList;
import java.util.List;

public class FotografoAmatoriale extends UtenteRegistrato{

    private List<UtenteRegistrato> listaFotProNotificheAttive;

    //costruttore FotografoAmatoriale con listaFotProNotificheAttive vuota
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            String dataNascita,
            Credenziali credenziali
    ) {
        super(nome, cognome, email, dataNascita, credenziali);
        this.listaFotProNotificheAttive = new ArrayList<>();    /* inizializza listaFotProNotificheAttive vuota */
    }

    // Costruttore FotografoAmatoriale con listaFotProNotificheAttive presente
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            String dataNascita,
            Credenziali credenziali,
            List<UtenteRegistrato> listaFotProNotificheAttive) {

        super(nome, cognome, email, dataNascita, credenziali);
        this.listaFotProNotificheAttive = new ArrayList<>(listaFotProNotificheAttive);
    }
}
