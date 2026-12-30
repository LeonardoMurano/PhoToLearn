package ui.javafx.components;

import javafx.scene.control.CheckBox;

public class AppCheckBox extends CheckBox {

    public AppCheckBox(String text) {
        super(text);
        getStyleClass().add("app-checkbox");
    }
}
