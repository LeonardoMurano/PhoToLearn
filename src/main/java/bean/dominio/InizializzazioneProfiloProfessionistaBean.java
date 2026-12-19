package bean.dominio;

import model.Fotografia;
import model.Tematica;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bean di supporto per la creazione di nuove istanze di FotografoProfessionista:
 * incapsula i dati specifici di FotografoProfessionista,
 * migliorando la leggibilità dei suoi costruttori.
 */
public class InizializzazioneProfiloProfessionistaBean {

    private final String descrizioneProfilo;
    private final Set<Tematica> tematiche;
    private final List<Fotografia> fotografie;
    private final boolean flagFotografie;

    public InizializzazioneProfiloProfessionistaBean(
            String descrizioneProfilo,
            Set<Tematica> tematiche,
            List<Fotografia> fotografie
    ) {
        this.descrizioneProfilo = descrizioneProfilo;

        if (tematiche==null) {
            this.tematiche = new HashSet<Tematica>();
        } else {
            this.tematiche = new HashSet<Tematica>(tematiche);
        }

        if (fotografie==null) {
            this.fotografie = new ArrayList<Fotografia>();
            flagFotografie = false;

        } else {
            this.fotografie = new ArrayList<Fotografia>(fotografie);
            flagFotografie = true;

        }
    }

    public String getDescrizioneProfilo() {
        return descrizioneProfilo;
    }

    public Set<Tematica> getTematiche() {
        return new HashSet<Tematica>(tematiche);
    }

    public List<Fotografia> getFotografie() {
        return new ArrayList<Fotografia>(fotografie);
    }

    public boolean getFlagFotografie() {
        return flagFotografie;
    }
}
