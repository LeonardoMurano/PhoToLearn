package ui.javafx.components;

import javafx.scene.control.Label;

public class AppTitle extends Label {

    public AppTitle(String text) {
        super(text);
        getStyleClass().add("app-title");
    }
}
