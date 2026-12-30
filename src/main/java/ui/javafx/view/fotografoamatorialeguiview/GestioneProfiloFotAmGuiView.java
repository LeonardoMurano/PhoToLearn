package ui.javafx.view.fotografoamatorialeguiview;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.javafx.components.AppButton;
import ui.javafx.components.AppDatePicker;
import ui.javafx.components.AppLabel;
import ui.javafx.components.AppPasswordField;
import ui.javafx.components.AppSubtitle;
import ui.javafx.components.AppTextField;
import ui.javafx.components.AppTitle;

import java.time.LocalDate;
import java.util.Objects;

public class GestioneProfiloFotAmGuiView {

    private final VBox root;


    public GestioneProfiloFotAmGuiView() {

        root = new VBox(25);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(35));
        root.setMaxWidth(750);
    }


    public Node getRoot() {
        return root;
    }


    // -------------------- VISUALIZZAZIONE PROFILO --------------------

    public void mostraProfilo(
            String username,
            String nome,
            String cognome,
            String dataNascita,
            String email,
            Runnable onModifica
    ) {

        Objects.requireNonNull(onModifica);

        // 1 - Creazione intestazione

        AppTitle titolo = new AppTitle("Gestione profilo");

        AppSubtitle sottotitolo =
                new AppSubtitle("Visualizza le informazioni del tuo profilo.");

        VBox intestazione = new VBox(10, titolo, sottotitolo);
        intestazione.setAlignment(Pos.CENTER);

        // 2 - Creazione riquadro informazioni

        VBox informazioni = new VBox(18);
        informazioni.setPadding(new Insets(25));
        informazioni.setMaxWidth(Double.MAX_VALUE);
        informazioni.getStyleClass().add("profile-card");

        AppSubtitle titoloInformazioni =
                new AppSubtitle("Il tuo profilo");

        informazioni.getChildren().addAll(
                titoloInformazioni,
                creaRigaInformazione("Username", username),
                creaRigaInformazione("Nome", nome),
                creaRigaInformazione("Cognome", cognome),
                creaRigaInformazione("Data di nascita", dataNascita),
                creaRigaInformazione("Email", email)
        );

        // 3 - Creazione pulsante modifica

        AppButton pulsanteModifica =
                new AppButton("Modifica profilo");

        pulsanteModifica.setMaxWidth(Double.MAX_VALUE);
        pulsanteModifica.setOnAction(event -> onModifica.run());

        // 4 - Aggiornamento schermata

        root.getChildren().setAll(
                intestazione,
                informazioni,
                pulsanteModifica
        );
    }


    // -------------------- MODIFICA PROFILO --------------------

    public void mostraModificaProfilo(
            String nome,
            String cognome,
            LocalDate dataNascita,
            ModificaProfiloCallback onSalva,
            Runnable onAnnulla
    ) {

        Objects.requireNonNull(onSalva);
        Objects.requireNonNull(onAnnulla);

        // 1 - Creazione intestazione
        AppTitle titolo = new AppTitle("Modifica profilo");

        AppSubtitle sottotitolo =
                new AppSubtitle("Inserisci i nuovi valori del tuo profilo.");

        VBox intestazione = new VBox(10, titolo, sottotitolo);
        intestazione.setAlignment(Pos.CENTER);

        // 2 - Creazione campi di input
        AppTextField campoNome = new AppTextField();
        campoNome.setText(nome);
        campoNome.setPromptText("Nome");

        AppTextField campoCognome = new AppTextField();
        campoCognome.setText(cognome);
        campoCognome.setPromptText("Cognome");

        AppDatePicker campoDataNascita = new AppDatePicker();
        campoDataNascita.setValue(dataNascita);
        campoDataNascita.setMaxWidth(Double.MAX_VALUE);

        AppPasswordField campoPassword = new AppPasswordField();
        campoPassword.setPromptText("Lascia vuoto per mantenere la password attuale");

        // 3 - Creazione riquadro di modifica
        VBox form = new VBox(18);
        form.setPadding(new Insets(25));
        form.setMaxWidth(Double.MAX_VALUE);
        form.getStyleClass().add("profile-card");

        form.getChildren().addAll(
                creaCampo("Nome", campoNome),
                creaCampo("Cognome", campoCognome),
                creaCampo("Data di nascita", campoDataNascita),
                creaCampo("Nuova password", campoPassword)
        );

        // 4 - Creazione pulsanti
        AppButton pulsanteSalva =
                new AppButton("Salva modifiche");

        AppButton pulsanteAnnulla =
                new AppButton("Annulla");

        pulsanteSalva.setMaxWidth(Double.MAX_VALUE);
        pulsanteAnnulla.setMaxWidth(Double.MAX_VALUE);

        pulsanteSalva.setOnAction(event ->
                onSalva.onSalva(
                        campoNome.getText(),
                        campoCognome.getText(),
                        campoDataNascita.getValue(),
                        campoPassword.getText()
                )
        );

        pulsanteAnnulla.setOnAction(event -> onAnnulla.run());

        HBox pulsanti = new HBox(15, pulsanteSalva, pulsanteAnnulla);
        pulsanti.setAlignment(Pos.CENTER);
        HBox.setHgrow(pulsanteSalva, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(pulsanteAnnulla, javafx.scene.layout.Priority.ALWAYS);

        // 5 - Aggiornamento schermata
        root.getChildren().setAll(
                intestazione,
                form,
                pulsanti
        );
    }


    // -------------------- COMPONENTI DI SUPPORTO --------------------

    private VBox creaRigaInformazione(String etichetta, String valore) {

        AppLabel nomeCampo = new AppLabel(etichetta);

        Label valoreCampo = new Label(valore);
        valoreCampo.setWrapText(true);
        valoreCampo.setStyle("-fx-font-weight: bold; -fx-text-fill: #1D4565;");

        VBox riga = new VBox(5, nomeCampo, valoreCampo);
        return riga;
    }


    private VBox creaCampo(String etichetta, Node campo) {

        AppLabel label = new AppLabel(etichetta);

        VBox contenitore = new VBox(7, label, campo);
        contenitore.setMaxWidth(Double.MAX_VALUE);

        return contenitore;
    }


    // -------------------- CALLBACK --------------------

    @FunctionalInterface
    public interface ModificaProfiloCallback {

        void onSalva(
                String nome,
                String cognome,
                LocalDate dataNascita,
                String password
        );
    }
}

