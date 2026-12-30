package ui.javafx.view.fotografoprofessionistaguiview;

import java.util.Set;

public record ProfiloFotografoProfessionistaViewData(
        String username,
        String nome,
        String cognome,
        String dataNascita,
        String email,
        String descrizioneProfilo,
        Set<String> tematiche
) {
}
