package ui.javafx.view.fotografoprofessionistaguiview;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import ui.javafx.components.*;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.function.BiConsumer;

public class GestioneProfiloFotProGuiView {

    private final VBox root;

    private Label nomeFileSelezionato;
    private AppButton pulsanteConfermaAggiunta;

    private AppButton pulsanteSelezionaFile;

    public GestioneProfiloFotProGuiView() {
        root = new VBox(25);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(35));
        root.setMaxWidth(850);
    }

    public Node getRoot() {
        return root;
    }

    // -------------------- VISUALIZZAZIONE PROFILO --------------------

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
        descrizione.setMaxWidth(Double.MAX_VALUE);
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
        testoDescrizione.setMaxWidth(Double.MAX_VALUE);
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
        AppButton pulsanteModifica = new AppButton("Modifica profilo");

        pulsanteModifica.setPrefWidth(160);

        pulsanteModifica.setOnAction(event -> onModifica.run());

        AppButton pulsanteFotografie = new AppButton("Gestisci fotografie");

        pulsanteFotografie.setPrefWidth(160);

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

    // -------------------- MODIFICA PROFILO --------------------

    public void mostraModificaProfilo(
            ModificaProfiloFotografoProfessionistaViewData dati,
            ModificaProfiloCallback onSalva,
            Runnable onAnnulla
    ) {

        Objects.requireNonNull(dati);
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
        campoNome.setText(dati.nome());

        AppTextField campoCognome = new AppTextField();
        campoCognome.setText(dati.cognome());

        AppDatePicker campoDataNascita = new AppDatePicker();
        campoDataNascita.setValue(dati.dataNascita());

        AppPasswordField campoPassword = new AppPasswordField();
        campoPassword.setPromptText(
                "Lascia vuoto per mantenere la password attuale"
        );

        // 3 - Descrizione
        AppTextArea campoDescrizione = new AppTextArea();
        if (dati.descrizioneProfilo() == null) {
            campoDescrizione.setText("");
        } else {
            campoDescrizione.setText(dati.descrizioneProfilo());
        }
        campoDescrizione.setWrapText(true);
        campoDescrizione.setPrefRowCount(4);

        // 4 - Tematiche
        VBox sezioneTematiche = new VBox(12);

        AppLabel labelTematiche = new AppLabel(
                "Tematiche fotografiche"
        );

        FlowPane contenitoreTematiche = new FlowPane();
        contenitoreTematiche.setHgap(15);
        contenitoreTematiche.setVgap(12);

        Map<String, AppCheckBox> checkboxTematiche = new HashMap<>();

        for (String tematica : dati.tematicheDisponibili()) {
            AppCheckBox checkbox = new AppCheckBox(tematica);

            checkbox.setSelected(
                    dati.tematicheSelezionate().contains(tematica)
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
        AppButton pulsanteSalva = new AppButton("Salva modifiche");

        pulsanteSalva.setPrefWidth(160);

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

        AppButton pulsanteAnnulla = new AppButton("Annulla");

        pulsanteAnnulla.setPrefWidth(160);

        pulsanteAnnulla.setOnAction(event -> onAnnulla.run());

        HBox pulsanti = new HBox(15, pulsanteSalva, pulsanteAnnulla);
        pulsanti.setAlignment(Pos.CENTER);

        root.getChildren().setAll(
                intestazione,
                form,
                pulsanti
        );
    }


    // -------------------- GESTIONE FOTOGRAFIE --------------------

    public void mostraGestioneFotografie(
            Runnable onAggiungi,
            Runnable onModifica,
            Runnable onElimina,
            Runnable onIndietro
    ) {

        Objects.requireNonNull(onAggiungi);
        Objects.requireNonNull(onModifica);
        Objects.requireNonNull(onElimina);
        Objects.requireNonNull(onIndietro);

        // 1 - Intestazione
        VBox intestazione = new VBox(8);
        intestazione.setAlignment(Pos.CENTER);

        AppTitle titolo = new AppTitle("Gestione fotografie");
        AppSubtitle sottotitolo =
                new AppSubtitle("Gestisci le fotografie presenti nel tuo profilo.");

        intestazione.getChildren().addAll(titolo, sottotitolo);

        // 2 - Pulsanti delle operazioni
        AppButton pulsanteAggiungi =
                new AppButton("Aggiungi fotografia");
        pulsanteAggiungi.setPrefWidth(170);
        pulsanteAggiungi.setOnAction(event -> onAggiungi.run());

        AppButton pulsanteModifica =
                new AppButton("Modifica fotografia");
        pulsanteModifica.setPrefWidth(170);
        pulsanteModifica.setOnAction(event -> onModifica.run());

        AppButton pulsanteElimina =
                new AppButton("Elimina fotografia");
        pulsanteElimina.setPrefWidth(170);
        pulsanteElimina.setOnAction(event -> onElimina.run());

        VBox operazioni = new VBox(15);
        operazioni.setAlignment(Pos.CENTER);

        operazioni.getChildren().addAll(
                pulsanteAggiungi,
                pulsanteModifica,
                pulsanteElimina
        );

        // 3 - Area centrale per le operazioni
        StackPane areaOperazioni = new StackPane(operazioni);
        VBox.setVgrow(areaOperazioni, Priority.ALWAYS);

        // 4 - Pulsante Indietro
        AppButton pulsanteIndietro = new AppButton("Indietro");
        pulsanteIndietro.setPrefWidth(160);
        pulsanteIndietro.setOnAction(event -> onIndietro.run());

        HBox navigazione = new HBox(pulsanteIndietro);
        navigazione.setAlignment(Pos.CENTER);

        // 5 - Aggiornamento schermata
        root.getChildren().setAll(
                intestazione,
                areaOperazioni,
                navigazione
        );
    }


    // -------------------- AGGIUNTA FOTOGRAFIA --------------------

    public void mostraAggiuntaFotografia(
            Runnable onSelezionaFile,
            BiConsumer<String, String> onConferma,
            Runnable onAnnulla
    ) {
        Objects.requireNonNull(onSelezionaFile);
        Objects.requireNonNull(onConferma);
        Objects.requireNonNull(onAnnulla);

        // 1 - Intestazione
        VBox intestazione = new VBox(8);
        intestazione.setAlignment(Pos.CENTER);

        AppTitle titolo = new AppTitle("Aggiunta fotografia");

        AppSubtitle sottotitolo =
                new AppSubtitle(
                        "Seleziona una fotografia da aggiungere al tuo profilo."
                );

        intestazione.getChildren().addAll(
                titolo,
                sottotitolo
        );

        // 2 - Selezione del file
        nomeFileSelezionato =
                new Label("Nessuna fotografia selezionata.");

        nomeFileSelezionato.setWrapText(true);
        nomeFileSelezionato.setStyle("-fx-text-fill: #8297A9;");

        pulsanteSelezionaFile =
                new AppButton("Seleziona fotografia");

        pulsanteSelezionaFile.setPrefWidth(190);

        pulsanteSelezionaFile.setOnAction(
                event -> onSelezionaFile.run()
        );

        VBox selezioneFile = new VBox(12);
        selezioneFile.setAlignment(Pos.CENTER);

        selezioneFile.getChildren().addAll(
                pulsanteSelezionaFile,
                nomeFileSelezionato
        );

        // 3 - Informazioni facoltative
        AppTextField campoLuogo = new AppTextField();
        campoLuogo.setPromptText("Luogo di scatto (facoltativo)");

        AppTextArea campoDescrizione = new AppTextArea();
        campoDescrizione.setPromptText(
                "Descrizione della fotografia (facoltativa)"
        );
        campoDescrizione.setWrapText(true);
        campoDescrizione.setPrefRowCount(4);

        VBox informazioni = new VBox(18);
        informazioni.setPadding(new Insets(25));
        informazioni.getStyleClass().add("profile-card");

        informazioni.getChildren().addAll(
                creaCampo("Luogo di scatto", campoLuogo),
                creaCampo("Descrizione", campoDescrizione)
        );

        // 4 - Pulsante di conferma
        pulsanteConfermaAggiunta =
                new AppButton("Aggiungi fotografia");

        pulsanteConfermaAggiunta.setPrefWidth(190);

        // Il pulsante di conferma viene abilitato in seguito alla selezione della fotografia
        pulsanteConfermaAggiunta.setDisable(true);

        pulsanteConfermaAggiunta.setOnAction(event ->
                onConferma.accept(
                        campoLuogo.getText(),
                        campoDescrizione.getText()
                )
        );

        // 5 - Pulsante di annullamento
        AppButton pulsanteAnnulla = new AppButton("Annulla");
        pulsanteAnnulla.setPrefWidth(190);

        pulsanteAnnulla.setOnAction(
                event -> onAnnulla.run()
        );

        // 6 - Contenitore dei pulsanti
        HBox pulsanti = new HBox(
                15,
                pulsanteConfermaAggiunta,
                pulsanteAnnulla
        );

        pulsanti.setAlignment(Pos.CENTER);

        // 7 - Aggiornamento della schermata
        root.getChildren().setAll(
                intestazione,
                selezioneFile,
                informazioni,
                pulsanti
        );
    }


    public void aggiornaFileSelezionato(String nomeFile) {

        Objects.requireNonNull(nomeFile);

        nomeFileSelezionato.setText(nomeFile);
        nomeFileSelezionato.setStyle("-fx-text-fill: #1D4565;");

        // Abilita il pulsante per confermare l'aggiunta della fotografia
        pulsanteConfermaAggiunta.setDisable(false);
    }


    public void mostraFotografia(
            FotografiaViewData fotografia,
            Runnable onTorna
    ) {
        Objects.requireNonNull(fotografia);
        Objects.requireNonNull(onTorna);

        // 1 - Intestazione
        VBox intestazione = new VBox(8);
        intestazione.setAlignment(Pos.CENTER);

        AppTitle titolo = new AppTitle("Fotografia aggiunta");

        AppSubtitle sottotitolo =
                new AppSubtitle(
                        "La fotografia è stata aggiunta correttamente al tuo profilo."
                );

        intestazione.getChildren().addAll(
                titolo,
                sottotitolo
        );

        // 2 - Immagine

        Image immagine = new Image(
                new ByteArrayInputStream(fotografia.contenuto())
        );

        ImageView immagineView = new ImageView(immagine);
        immagineView.setPreserveRatio(true);

        // Dimensioni massime dell'area visiva
        double larghezzaMassima = 650;
        double altezzaMassima = 400;

        // Verifica se l'orientamento prevede uno scambio delle dimensioni
        boolean orientamentoRuotato = fotografia.orientamento() != null
                && fotografia.orientamento() >= 5
                && fotografia.orientamento() <= 8;

        // Per le fotografie ruotate, scambia larghezza e altezza disponibili
        if (orientamentoRuotato) {
            immagineView.setFitWidth(altezzaMassima);
            immagineView.setFitHeight(larghezzaMassima);
        } else {
            immagineView.setFitWidth(larghezzaMassima);
            immagineView.setFitHeight(altezzaMassima);
        }

        // Applica l'orientamento alla fotografia
        applicaOrientamento(immagineView, fotografia.orientamento());

        // Group tiene conto delle trasformazioni applicate all'immagine
        Group gruppoImmagine = new Group(immagineView);

        // Contenitore dell'immagine
        StackPane contenitoreImmagine = new StackPane(gruppoImmagine);
        contenitoreImmagine.setAlignment(Pos.CENTER);

        // 3 - Informazioni della fotografia

        GridPane grigliaInformazioni = new GridPane();
        grigliaInformazioni.setHgap(35);
        grigliaInformazioni.setVgap(18);
        grigliaInformazioni.setMaxWidth(Double.MAX_VALUE);

        // Imposta che le colonne occupino ciascuna il 50% dello spazio disponibile
        ColumnConstraints colonnaSinistra = new ColumnConstraints();
        colonnaSinistra.setPercentWidth(50);
        colonnaSinistra.setHgrow(Priority.ALWAYS);

        ColumnConstraints colonnaDestra = new ColumnConstraints();
        colonnaDestra.setPercentWidth(50);
        colonnaDestra.setHgrow(Priority.ALWAYS);

        grigliaInformazioni.getColumnConstraints().addAll(
                colonnaSinistra,
                colonnaDestra
        );

        // Aggiunge contenuti alle colonne
        grigliaInformazioni.add(
                creaRigaInformazione("Luogo dello scatto", fotografia.luogo()),
                0, 0
        );
        grigliaInformazioni.add(
                creaRigaInformazione("Data dello scatto", fotografia.data()),
                1, 0
        );

        grigliaInformazioni.add(
                creaRigaInformazione("Orario dello scatto", fotografia.orario()),
                0, 1
        );
        grigliaInformazioni.add(
                creaRigaInformazione("Fotocamera", fotografia.modelloFotocamera()),
                1, 1
        );

        grigliaInformazioni.add(
                creaRigaInformazione("Diaframma", fotografia.diaframma()),
                0, 2
        );
        grigliaInformazioni.add(
                creaRigaInformazione("Tempo di posa", fotografia.tempoPosa()),
                1, 2
        );

        grigliaInformazioni.add(
                creaRigaInformazione("ISO", fotografia.iso()),
                0, 3
        );

        // La descrizione è mantenuta a larghezza completa
        VBox informazioni = new VBox(20);
        informazioni.setPadding(new Insets(25));
        informazioni.getStyleClass().add("profile-card");

        informazioni.getChildren().addAll(
                grigliaInformazioni,
                creaRigaInformazione("Descrizione", fotografia.descrizione())
        );

        // Il nome è mantenuto a lunghezza intera
        Label nomeFotografia = new Label(fotografia.nome());
        nomeFotografia.getStyleClass().add("app-subtitle");
        nomeFotografia.setMaxWidth(Double.MAX_VALUE);
        nomeFotografia.setAlignment(Pos.CENTER);

        // 4 - Contenuto della schermata
        VBox contenutoFotografia = new VBox(20);

        contenutoFotografia.setAlignment(Pos.TOP_CENTER);

        contenutoFotografia.getChildren().addAll(
                contenitoreImmagine,
                nomeFotografia,
                informazioni
        );

        // 5 - Area scorrevole
        ScrollPane areaContenuto =
                new AppScrollPane(contenutoFotografia);

        // 6 - Pulsante di ritorno
        AppButton pulsanteRitorno =
                new AppButton("Torna alla gestione delle fotografie");

        pulsanteRitorno.setPrefWidth(300);

        pulsanteRitorno.setOnAction(
                event -> onTorna.run()
        );

        HBox contenitorePulsante = new HBox(pulsanteRitorno);
        contenitorePulsante.setAlignment(Pos.CENTER);

        // 7 - Aggiornamento della schermata
        root.getChildren().setAll(
                intestazione,
                areaContenuto,
                contenitorePulsante
        );

        VBox.setVgrow(areaContenuto, Priority.ALWAYS);
    }


    private void applicaOrientamento(
            ImageView immagineView,
            Integer orientamento
    ) {
        if (orientamento == null) {
            return;
        }

        switch (orientamento) {

            case 1 -> {
                // Orientamento normale
            }

            case 2 -> immagineView.setScaleX(-1);

            case 3 -> immagineView.setRotate(180);

            case 4 -> immagineView.setScaleY(-1);

            case 5 -> {
                immagineView.setRotate(90);
                immagineView.setScaleX(-1);
            }

            case 6 -> immagineView.setRotate(90);

            case 7 -> {
                immagineView.setRotate(270);
                immagineView.setScaleX(-1);
            }

            case 8 -> immagineView.setRotate(270);

            default -> throw new IllegalArgumentException(
                    "Orientamento EXIF non valido."
            );

        }
    }

    // -------------------- COMPONENTI DI SUPPORTO --------------------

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

