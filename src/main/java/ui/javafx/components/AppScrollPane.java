package ui.javafx.components;

import javafx.scene.Node;
import javafx.scene.control.ScrollPane;

public class AppScrollPane extends ScrollPane {

    public AppScrollPane(Node contenuto) {

        super(contenuto);

        getStyleClass().add("app-scroll-pane");

        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setPannable(true);
    }
}
