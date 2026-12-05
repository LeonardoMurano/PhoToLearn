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

    //costruttore FotografoProfessionista con lista di riferimenti a istanze di Fotografie inizializzata vuota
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

    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            String username,
            String password,
            Ruolo ruolo){

        super(nome, cognome, email, dataNascita, username, password, ruolo);
        this.descrizioneProfilo = null;
        this.tematiche = new HashSet<>();
        this.fotografie = new ArrayList<>();
    }


    public String getDescrizioneProfilo() {
        return descrizioneProfilo;
    }


    //DA AGGIUNGERE CONTROLLI SINTATTICI
}
