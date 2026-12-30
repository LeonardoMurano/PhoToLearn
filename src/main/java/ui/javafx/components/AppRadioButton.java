package ui.javafx.components;

import javafx.scene.control.RadioButton;

public class AppRadioButton extends RadioButton {

    public AppRadioButton(String text) {
        super(text);

        getStyleClass().add("app-radio-button");
    }
}
