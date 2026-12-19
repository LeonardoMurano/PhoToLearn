package bean.presentazione;

import model.Ruolo;

import java.util.HashSet;
import java.util.Set;

public class ProfiloFotografoProfessionistaBean extends ProfiloBean {

    private String descrizioneProfilo;
    private Set<String> tematiche;
    private final Ruolo ruolo;


    public ProfiloFotografoProfessionistaBean(
            ProfiloBean profiloBean,
            String descrizioneProfilo,
            Set<String> tematiche
    ) {
        super(profiloBean);
        this.descrizioneProfilo = descrizioneProfilo;
        if (tematiche == null) {
            this.tematiche = new HashSet<>();
        } else {
            this.tematiche = new HashSet<>(tematiche);
        }
        this.ruolo = Ruolo.FOTOGRAFOPROFESSIONISTA;
    }


    public String getDescrizioneProfilo() {
        return descrizioneProfilo;
    }

    public void setDescrizioneProfilo(String descrizioneProfilo) {
        this.descrizioneProfilo = descrizioneProfilo;
    }

    public Set<String> getTematiche() {
        return new HashSet<>(tematiche);
    }

    public void setTematiche(Set<String> tematiche) {
        if (tematiche == null) {
            this.tematiche = new HashSet<>();
        } else {
            this.tematiche = new HashSet<>(tematiche);
        }
    }

    public Ruolo getRuolo() {
        return ruolo;
    }
}
