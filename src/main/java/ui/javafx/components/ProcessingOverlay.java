package ui.javafx.components;

import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;

public class ProcessingOverlay extends StackPane {

    public ProcessingOverlay() {

        // 1 - Creazione messaggio
        AppSubtitle messaggio = new AppSubtitle("Elaborazione in corso...");
        messaggio.getStyleClass().add("processing-message");

        // 2 - Configurazione contenitore
        setAlignment(Pos.CENTER);
        setPickOnBounds(true);

        // 3 - Associazione componenti
        getChildren().add(messaggio);
    }
}
