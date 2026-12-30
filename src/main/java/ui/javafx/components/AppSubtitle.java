package ui.javafx.components;

import javafx.scene.control.Label;

public class AppSubtitle extends Label {

    public AppSubtitle(String text) {
        super(text);
        getStyleClass().add("app-subtitle");
    }
}
