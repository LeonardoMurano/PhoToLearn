package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FotografoProfessionista extends UtenteRegistrato{

    private String descrizioneProfilo;
    private Set<Tematica> tematiche;
    private List<Fotografia> fotografie;

    //costruttore FotografoProfessionista con lista di riferimenti a istanze di Fotografie vuota && Credenziali già costruita
    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali,
            String descrizioneProfilo,
            Set<Tematica> tematiche) {

        super(nome, cognome, email, dataNascita, credenziali);

        this.descrizioneProfilo = descrizioneProfilo;
        this.tematiche = new HashSet<>(tematiche);
        this.fotografie = new ArrayList<>();
    }

    //costruttore FotografoProfessionista con tematiche, fotografie, descrizioneProfilo vuote && Credenziali da costruire
    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            String username,
            String password,
            Ruolo ruolo
    ){
        this(nome, cognome, email, dataNascita, username, password, ruolo, null, new HashSet<>(), new ArrayList<>());
    }


    //costruttore FotografoProfessionista con oggetto Credenziali da costruire
    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            String username,
            String password,
            Ruolo ruolo,
            String descrizioneProfilo,
            Set<Tematica> tematiche,
            List<Fotografia> fotografie
    ){
        super(nome, cognome, email, dataNascita, username, password, ruolo);

        validaDescrizioneProfilo(descrizioneProfilo);

        this.descrizioneProfilo = descrizioneProfilo;

        this.tematiche = new HashSet<>(tematiche);

        this.fotografie = new ArrayList<>(fotografie);

    }




    //DA AGGIUNGERE CONTROLLI SINTATTICI

    private void validaDescrizioneProfilo(String descrizioneProfilo) {

        if (descrizioneProfilo != null && descrizioneProfilo.length() > 250) {
            throw new IllegalArgumentException(
                    "La descrizione del profilo non può superare 250 caratteri."
            );
        }
    }


    // getter specifici di FotografoProfessionista

    public String getDescrizioneProfilo() {
        return descrizioneProfilo;
    }

    public Set<Tematica> getTematiche() {
        return new HashSet<>(tematiche);
    }

    public List<Fotografia> getFotografie(){
        return new ArrayList<>(fotografie);
    }
}
