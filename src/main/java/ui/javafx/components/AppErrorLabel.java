package ui.javafx.components;

public class AppErrorLabel extends AppLabel {

    public AppErrorLabel(String text) {
        super(text);
        getStyleClass().add("app-error-label");
        setWrapText(true);
    }
}
