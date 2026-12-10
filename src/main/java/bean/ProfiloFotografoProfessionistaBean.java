package bean;

import java.time.LocalDate;
import java.util.Set;

public class ProfiloFotografoProfessionistaBean extends ProfiloBean {

    private String descrizioneProfilo;
    private Set<String> tematiche;

    public ProfiloFotografoProfessionistaBean(
            String username,
            String nome,
            String cognome,
            LocalDate dataNascita,
            String email,
            String descrizioneProfilo,
            Set<String> tematiche
    ) {
        this(username, nome, cognome, dataNascita, email, descrizioneProfilo, tematiche, null);
    }

    public ProfiloFotografoProfessionistaBean(
            String username,
            String nome,
            String cognome,
            LocalDate dataNascita,
            String email,
            String descrizioneProfilo,
            Set<String> tematiche,
            String password
    ) {
        super(username, nome, cognome, dataNascita, email, password);
        this.descrizioneProfilo = descrizioneProfilo;
        this.tematiche = tematiche;
    }


    public String getDescrizioneProfilo() {
        return descrizioneProfilo;
    }

    public void setDescrizioneProfilo(String descrizioneProfilo) {
        this.descrizioneProfilo = descrizioneProfilo;
    }

    public Set<String> getTematiche() {
        return tematiche;
    }

    public void setTematiche(Set<String> tematiche) {
        this.tematiche = tematiche;
    }
}
