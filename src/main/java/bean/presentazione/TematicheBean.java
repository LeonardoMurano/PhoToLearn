package bean.presentazione;

import java.util.HashSet;
import java.util.Set;

public class TematicheBean {

    private final Set<String> tematiche;

    public TematicheBean(Set<String> tematicheDisponibili) {

        this.tematiche = new HashSet<>(tematicheDisponibili);
    }

    public Set<String> getTematiche() {
        return tematiche;
    }
}
