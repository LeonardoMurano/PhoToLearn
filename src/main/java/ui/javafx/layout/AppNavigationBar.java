package ui.javafx.layout;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import ui.javafx.components.AppButton;

import java.util.Objects;

public class AppNavigationBar extends HBox {

    private final AppButton dashboardButton;
    private final AppButton profiloButton;
    private final AppButton studioButton;
    private final AppButton esciButton;


    public AppNavigationBar(
            Runnable onDashboard,
            Runnable onProfilo,
            Runnable onStudio,
            Runnable onEsci
    ) {

        Objects.requireNonNull(onDashboard);
        Objects.requireNonNull(onProfilo);
        Objects.requireNonNull(onStudio);
        Objects.requireNonNull(onEsci);

        // 1 - Creazione pulsanti

        dashboardButton = new AppButton("Dashboard");
        profiloButton = new AppButton("Profilo");
        studioButton = new AppButton("Studia fotografia");
        esciButton = new AppButton("Esci");

        // 2 - Associazione callback

        dashboardButton.setOnAction(event -> onDashboard.run());
        profiloButton.setOnAction(event -> onProfilo.run());
        studioButton.setOnAction(event -> onStudio.run());
        esciButton.setOnAction(event -> onEsci.run());

        // 3 - Impostazione larghezza e altezza pulsanti

        for (AppButton button : new AppButton[]{
                dashboardButton,
                profiloButton,
                studioButton,
                esciButton
        }) {
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
            button.setPrefWidth(170);
            button.getStyleClass().add("app-nav-button");
        }

        // 4 - Configurazione contenitore

        getChildren().addAll(
                dashboardButton,
                profiloButton,
                studioButton,
                esciButton
        );

        // Centra i pulsanti verticalmente e orizzontalmente rispetto al contenitore cui appartengono
        setAlignment(Pos.CENTER);
        // Imposta 18 pixel di spazio sopra e sotto e 25 pixel a sinistra e a destra
        setPadding(new Insets(18, 25, 18, 25));
        // Imposta 15 pixel tra pulsanti consecutivi
        setSpacing(15);

        // Assegna una classe CSS all'intera barra
        getStyleClass().add("app-navigation-bar");
    }


    /**
     * Stabilisce quali pulsanti devono essere visibili in base alla modalità dell'applicazione:
     * @param modalita
     * AUTHENTICATED -> mostra tutti i pulsanti della appNavigationBar
     * AUTHENTICATION -> mostra unicamente il pulsante 'ESCI'
     * I pulsanti sono comunque considerati nel calcolo del layout, anche quando non visibili
     */
    public void aggiornaModalita(LayoutMode modalita) {

        Objects.requireNonNull(modalita);

        boolean autenticato = modalita == LayoutMode.AUTHENTICATED;

        dashboardButton.setVisible(autenticato);
        profiloButton.setVisible(autenticato);
        studioButton.setVisible(autenticato);

        // Esci è sempre visibile.
        esciButton.setVisible(true);
    }


    /**
     * Riceve la sezione in cui si trova attualmente l'utente e aggiorna lo stato dei pulsanti
     */
    public void aggiornaSezione(AppSection sezione) {

        Objects.requireNonNull(sezione);

        aggiornaStatoPulsante(
                dashboardButton,
                sezione == AppSection.DASHBOARD
        );

        aggiornaStatoPulsante(
                profiloButton,
                sezione == AppSection.PROFILE
        );

        aggiornaStatoPulsante(
                studioButton,
                sezione == AppSection.STUDY_PHOTOGRAPHY
        );
    }


    /**
     * Modifica l'aspetto e il comportamento di un pulsante
     */
    private void aggiornaStatoPulsante(
            AppButton button,
            boolean sezioneCorrente
    ) {

        // 1 - Disabilita/abilita button in funzione di sezioneCorrente
        button.setDisable(sezioneCorrente);

        // 2 - Modifica l'aspetto grafico di button, in funzione a sezioneCorrente
        if (sezioneCorrente) {
            if (!button.getStyleClass().contains("app-nav-button-current")) {
                button.getStyleClass().add("app-nav-button-current");
            }
        } else {
            button.getStyleClass().remove("app-nav-button-current");
        }
    }
}
