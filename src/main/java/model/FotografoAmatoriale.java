package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FotografoAmatoriale extends UtenteRegistrato{

    private List<UtenteRegistrato> listaFotProNotificheAttive;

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
        this.listaFotProNotificheAttive = new ArrayList<>(listaFotProNotificheAttive);
    }

    //costruttore FotografoAmatoriale con listaFotProNotificheAttive vuota && Credenziali costruita al proprio interno
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            String username,
            String password,
            Ruolo ruolo
    ){
        this(nome, cognome, email, dataNascita, username, password, ruolo, new ArrayList<>());
    }

    //costruttore FotografoAmatoriale con listaFotProNotificheAttive presente && Credenziali costruita al proprio interno
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            String username,
            String password,
            Ruolo ruolo,
            List<UtenteRegistrato> listaFotProNotificheAttive
    ){
        super(nome, cognome, email, dataNascita, username, password, ruolo);
        this.listaFotProNotificheAttive = new ArrayList<>(listaFotProNotificheAttive);
    }


    public List<UtenteRegistrato> getListaFotProNotificheAttive(){
        return listaFotProNotificheAttive;
    }
    //DA AGGIUNGERE CONTROLLI SINTATTICI
}
