package ui.javafx.view.fotografoprofessionistaguiview;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.javafx.components.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class GestioneProfiloFotProGuiView {

    private final VBox root;

    public GestioneProfiloFotProGuiView() {
        root = new VBox(25);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(35));
        root.setMaxWidth(850);
    }

    public Node getRoot() {
        return root;
    }

    /* ---- Visualizzazione del profilo ---- */

    public void mostraProfilo(
            ProfiloFotografoProfessionistaViewData profilo,
            Runnable onModifica,
            Runnable onGestisciFotografie
    ) {

        Objects.requireNonNull(profilo);
        Objects.requireNonNull(onModifica);
        Objects.requireNonNull(onGestisciFotografie);

        // 1 - Intestazione
        VBox intestazione = new VBox(8);
        intestazione.setAlignment(Pos.CENTER);

        AppTitle titolo = new AppTitle("Gestione profilo");
        AppSubtitle sottotitolo =
                new AppSubtitle("Visualizza e gestisci le informazioni del tuo profilo.");

        intestazione.getChildren().addAll(titolo, sottotitolo);

        // 2 - Informazioni personali
        VBox informazioni = new VBox(18);
        informazioni.setPadding(new Insets(25));
        informazioni.getStyleClass().add("profile-card");

        AppSubtitle titoloInformazioni =
                new AppSubtitle("Informazioni personali");

        informazioni.getChildren().addAll(
                titoloInformazioni,
                creaRigaInformazione("Username", profilo.username()),
                creaRigaInformazione("Nome", profilo.nome()),
                creaRigaInformazione("Cognome", profilo.cognome()),
                creaRigaInformazione("Data di nascita", profilo.dataNascita()),
                creaRigaInformazione("Email", profilo.email())
        );

        // 3 - Descrizione del profilo
        VBox descrizione = new VBox(10);
        descrizione.setPadding(new Insets(25));
        descrizione.getStyleClass().add("profile-card");

        AppSubtitle titoloDescrizione =
                new AppSubtitle("Descrizione del profilo");

        String descrizioneProfilo = profilo.descrizioneProfilo();
        Label testoDescrizione = new Label();
        if (descrizioneProfilo == null || descrizioneProfilo.isBlank()) {
            testoDescrizione.setText("Nessuna descrizione inserita.");
        } else {
            testoDescrizione.setText(descrizioneProfilo);
        }

        testoDescrizione.setWrapText(true);
        testoDescrizione.setStyle(
                "-fx-text-fill: #263D50;"
        );

        descrizione.getChildren().addAll(
                titoloDescrizione,
                testoDescrizione
        );

        // 4 - Tematiche
        VBox sezioneTematiche = new VBox(12);
        sezioneTematiche.setPadding(new Insets(25));
        sezioneTematiche.getStyleClass().add("profile-card");

        AppSubtitle titoloTematiche =
                new AppSubtitle("Tematiche fotografiche");

        FlowPane contenitoreTematiche = new FlowPane();
        contenitoreTematiche.setHgap(10);
        contenitoreTematiche.setVgap(10);

        Set<String> tematiche = profilo.tematiche();

        if (tematiche.isEmpty()) {
            Label nessunaTematica =
                    new Label("Nessuna tematica selezionata.");

            nessunaTematica.setStyle(
                    "-fx-text-fill: #8297A9;"
            );

            contenitoreTematiche.getChildren().add(nessunaTematica);
        } else {
            for (String tematica : tematiche) {
                Label etichetta = new Label(tematica);
                etichetta.setStyle(
                        "-fx-background-color: #D5E6F3;" +
                                "-fx-text-fill: #1D4565;" +
                                "-fx-padding: 7px 12px;" +
                                "-fx-background-radius: 6px;" +
                                "-fx-font-weight: bold;"
                );

                contenitoreTematiche.getChildren().add(etichetta);
            }
        }

        sezioneTematiche.getChildren().addAll(
                titoloTematiche,
                contenitoreTematiche
        );

        // 5 - Pulsanti
        AppButton pulsanteModifica =
                new AppButton("Modifica profilo");

        pulsanteModifica.setOnAction(event -> onModifica.run());

        AppButton pulsanteFotografie =
                new AppButton("Gestisci fotografie");

        pulsanteFotografie.setOnAction(
                event -> onGestisciFotografie.run()
        );

        HBox pulsanti = new HBox(15, pulsanteModifica, pulsanteFotografie);
        pulsanti.setAlignment(Pos.CENTER);

        root.getChildren().setAll(
                intestazione,
                informazioni,
                descrizione,
                sezioneTematiche,
                pulsanti
        );
    }

    /* ---- Modifica del profilo ---- */

    public void mostraModificaProfilo(
            String nome,
            String cognome,
            LocalDate dataNascita,
            String descrizioneProfilo,
            Set<String> tematicheDisponibili,
            Set<String> tematicheSelezionate,
            ModificaProfiloCallback onSalva,
            Runnable onAnnulla
    ) {

        Objects.requireNonNull(tematicheDisponibili);
        Objects.requireNonNull(tematicheSelezionate);
        Objects.requireNonNull(onSalva);
        Objects.requireNonNull(onAnnulla);

        // 1 - Intestazione
        VBox intestazione = new VBox(8);
        intestazione.setAlignment(Pos.CENTER);

        AppTitle titolo = new AppTitle("Modifica profilo");
        AppSubtitle sottotitolo =
                new AppSubtitle("Aggiorna le informazioni del tuo profilo.");

        intestazione.getChildren().addAll(titolo, sottotitolo);

        // 2 - Campi personali
        AppTextField campoNome = new AppTextField();
        campoNome.setText(nome);

        AppTextField campoCognome = new AppTextField();
        campoCognome.setText(cognome);

        AppDatePicker campoDataNascita = new AppDatePicker();
        campoDataNascita.setValue(dataNascita);

        AppPasswordField campoPassword = new AppPasswordField();
        campoPassword.setPromptText(
                "Lascia vuoto per mantenere la password attuale"
        );

        // 3 - Descrizione
        AppTextField campoDescrizione = new AppTextField();
        campoDescrizione.setText(
                descrizioneProfilo == null ? "" : descrizioneProfilo
        );

        // 4 - Tematiche
        VBox sezioneTematiche = new VBox(12);

        AppLabel labelTematiche = new AppLabel(
                "Tematiche fotografiche"
        );

        FlowPane contenitoreTematiche = new FlowPane();
        contenitoreTematiche.setHgap(15);
        contenitoreTematiche.setVgap(12);

        Map<String, CheckBox> checkboxTematiche = new java.util.HashMap<>();

        for (String tematica : tematicheDisponibili) {
            AppCheckBox checkbox = new AppCheckBox(tematica);

            checkbox.setSelected(
                    tematicheSelezionate.contains(tematica)
            );

            checkboxTematiche.put(tematica, checkbox);
            contenitoreTematiche.getChildren().add(checkbox);
        }

        sezioneTematiche.getChildren().addAll(
                labelTematiche,
                contenitoreTematiche
        );

        // 5 - Form
        VBox form = new VBox(18);
        form.setPadding(new Insets(25));
        form.getStyleClass().add("profile-card");

        form.getChildren().addAll(
                creaCampo("Nome", campoNome),
                creaCampo("Cognome", campoCognome),
                creaCampo("Data di nascita", campoDataNascita),
                creaCampo("Descrizione del profilo", campoDescrizione),
                sezioneTematiche,
                creaCampo("Password", campoPassword)
        );

        // 6 - Pulsanti
        AppButton pulsanteSalva =
                new AppButton("Salva modifiche");

        pulsanteSalva.setOnAction(event -> {
            Set<String> selezionate = new HashSet<>();

            checkboxTematiche.forEach((tematica, checkbox) -> {
                if (checkbox.isSelected()) {
                    selezionate.add(tematica);
                }
            });

            onSalva.onSalva(
                    campoNome.getText(),
                    campoCognome.getText(),
                    campoDataNascita.getValue(),
                    campoDescrizione.getText(),
                    selezionate,
                    campoPassword.getText()
            );
        });

        AppButton pulsanteAnnulla =
                new AppButton("Annulla");

        pulsanteAnnulla.setOnAction(event -> onAnnulla.run());

        HBox pulsanti = new HBox(15, pulsanteSalva, pulsanteAnnulla);
        pulsanti.setAlignment(Pos.CENTER);

        root.getChildren().setAll(
                intestazione,
                form,
                pulsanti
        );
    }

    /* ---- Componenti di supporto ---- */

    private VBox creaRigaInformazione(
            String etichetta,
            String valore
    ) {

        AppLabel nomeCampo = new AppLabel(etichetta);

        Label valoreCampo = new Label(valore);
        valoreCampo.setWrapText(true);
        valoreCampo.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: #1D4565;"
        );

        return new VBox(5, nomeCampo, valoreCampo);
    }

    private VBox creaCampo(String etichetta, Node campo) {

        AppLabel label = new AppLabel(etichetta);

        VBox contenitore = new VBox(7, label, campo);
        contenitore.setMaxWidth(Double.MAX_VALUE);

        return contenitore;
    }

    @FunctionalInterface
    public interface ModificaProfiloCallback {

        void onSalva(
                String nome,
                String cognome,
                LocalDate dataNascita,
                String descrizioneProfilo,
                Set<String> tematiche,
                String password
        );
    }
}

