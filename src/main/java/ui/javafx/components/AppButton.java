package ui.javafx.components;

import javafx.scene.control.Button;

public class AppButton extends Button {

    public AppButton(String text) {
        super(text);
        getStyleClass().add("app-button");
    }
}
