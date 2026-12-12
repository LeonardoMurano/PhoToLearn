package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FotografoAmatoriale extends UtenteRegistrato{

    private final List<UtenteRegistrato> listaFotProNotificheAttive;

    //costruttore FotografoAmatoriale con listaFotProNotificheAttive vuota
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali
    ){
        this(nome, cognome, email, dataNascita, credenziali, new ArrayList<>());
    }

    // Costruttore FotografoAmatoriale con listaFotProNotificheAttive presente
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali,
            List<UtenteRegistrato> listaFotProNotificheAttive
    ){
        super(nome, cognome, email, dataNascita, credenziali);

        if(listaFotProNotificheAttive == null){
            this.listaFotProNotificheAttive = new ArrayList<>(listaFotProNotificheAttive);
        } else {
            this.listaFotProNotificheAttive = new ArrayList<>(listaFotProNotificheAttive);
        }
    }



    public List<UtenteRegistrato> getListaFotProNotificheAttive(){
        return listaFotProNotificheAttive;
    }
    //DA AGGIUNGERE CONTROLLI SINTATTICI
}
