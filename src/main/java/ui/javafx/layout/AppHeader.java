package ui.javafx.layout;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import ui.javafx.components.AppTitle;
import ui.javafx.components.AppSubtitle;

import java.util.Objects;

public class AppHeader extends HBox {

    private final AppSubtitle titoloSezione;


    public AppHeader() {

        AppTitle titoloApplicazione = new AppTitle("PhoToLearn");

        titoloSezione = new AppSubtitle("");

        Region spazio = new Region();
        HBox.setHgrow(spazio, Priority.ALWAYS);

        getChildren().addAll(
                titoloApplicazione,
                spazio,
                titoloSezione
        );

        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(15, 25, 15, 25));
        setSpacing(15);

        getStyleClass().add("app-header");
    }


    public void aggiornaSezione(AppSection sezione) {
        Objects.requireNonNull(sezione);
        titoloSezione.setText(sezione.getTitolo());
    }
}
