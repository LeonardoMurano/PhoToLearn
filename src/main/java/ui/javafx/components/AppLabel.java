package ui.javafx.components;

import javafx.scene.control.Label;

public class AppLabel extends Label {

    public AppLabel(String text) {
        super(text);
        getStyleClass().add("app-label");
    }
}
