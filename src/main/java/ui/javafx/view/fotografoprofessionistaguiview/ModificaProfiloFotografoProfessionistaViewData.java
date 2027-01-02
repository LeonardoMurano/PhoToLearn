package ui.javafx.view.fotografoprofessionistaguiview;

import java.time.LocalDate;
import java.util.Set;

public record ModificaProfiloFotografoProfessionistaViewData(
        String nome,
        String cognome,
        LocalDate dataNascita,
        String descrizioneProfilo,
        Set<String> tematicheDisponibili,
        Set<String> tematicheSelezionate
) {
    public ModificaProfiloFotografoProfessionistaViewData {
        tematicheDisponibili = Set.copyOf(tematicheDisponibili);
        tematicheSelezionate = Set.copyOf(tematicheSelezionate);
    }
}
