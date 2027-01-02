package ui.javafx;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import ui.javafx.components.ProcessingOverlay;

import java.io.File;
import java.util.Objects;

public class GuiManager {

    // Riferimento all'oggetto che rappresenta una finestra dell'applicazione JavaFX
    private final Stage stage;

    // Contenitori grafici: dispongono uno sopra l'altro i propri figli, nell'ordine in cui sono inseriti

    // 1 - Contenitore radice: contiene al proprio interno gli altri contenitori grafici
    private final StackPane rootPane;

    // 2 - Contenitore che contiene la vista attualmente visualizzata
    private final StackPane contentArea;
    // 3 - Contenitore che contiene gli elementi che devono essere visualizzati sopra la schermata principale
    private final StackPane overlayArea;
    // 4 - Contenitore che contiene le finestre modali
    private final StackPane modalArea;
    // 5 - Contenitore che contiene le notifiche: VBox consente di specificare la distanza verticale
    //     che deve esserci tra diversi elementi appartenenti a notificationArea
    private final VBox notificationArea;


    public GuiManager(Stage stage) {

        this.stage = Objects.requireNonNull(stage);

        // 1 - Creazione contenitori grafici
        rootPane = new StackPane();

        contentArea = new StackPane();
        overlayArea = new StackPane();
        modalArea = new StackPane();
        notificationArea = new VBox(10);

        // 2 - Configurazione iniziale contenitori grafici

        // Imposta la dimensione di contentArea in modo da occupare tutta l'area disponibile
        contentArea.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // overlayArea all'avvio è non visibile e non deve essere considerato
        // dal contenitore padre nel calcolo del layout.
        overlayArea.setVisible(false);
        overlayArea.setManaged(false);
        // Imposta la dimensione di overlayArea in modo da occupare tutta l'area disponibile
        overlayArea.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // modalArea all'avvio è non visibile e non deve essere considerato
        // dal contenitore padre nel calcolo del layout.
        modalArea.setVisible(false);
        modalArea.setManaged(false);
        // Imposta la dimensione di modalArea in modo da occupare tutta l'area disponibile
        modalArea.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Allinea i contenuti della notificationArea in alto a destra, al proprio interno
        notificationArea.setAlignment(Pos.TOP_RIGHT);
        // Posiziona la notificationArea in alto a destra, sotto la barra superiore
        StackPane.setAlignment(notificationArea, Pos.TOP_RIGHT);
        StackPane.setMargin(notificationArea, new Insets(85, 25, 0, 0));
        // Rende i contenuti appartenenti alla notificationArea trasparenti agli eventi del mouse
        notificationArea.setMouseTransparent(true);

        // 3 - Composizione del contenitore principale
        rootPane.getChildren().addAll(
                contentArea,
                overlayArea,
                modalArea,
                notificationArea
        );

        // Allinea i contenuti della notificationArea in alto a destra, all'interno del contenitore padre
        StackPane.setAlignment(notificationArea, Pos.TOP_RIGHT);

        // 4 - Creazione della scena
        Scene scene = new Scene(rootPane, 1200, 800);

        // 5 - Caricamento del foglio di stile
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        getClass().getResource("/css/style.css")
                ).toExternalForm()
        );

        // 6 - Associazione della scena allo stage
        stage.setScene(scene);
    }


    /**
     * Sostituisce la vista attualmente visualizzata.
     */
    public void setView(Node view) {

        Objects.requireNonNull(view);

        // Inserisce la vista ricevuta in contentArea, rimuovendo le componenti precedentemente presenti
        contentArea.getChildren().setAll(view);
    }


    /**
     * Mostra un elemento grafico sovrapposto alla vista corrente.
     */
    public void showOverlay(Node view) {

        Objects.requireNonNull(view);

        // 1 - Inserisce il componente ricevuto in overlayArea, rimuovendo eventuali contenuti precedenti
        overlayArea.getChildren().setAll(view);

        // 2 - Include l'area nel layout e la rende visibile
        overlayArea.setManaged(true);
        overlayArea.setVisible(true);
    }


    /**
     * Nasconde l'overlay.
     */
    public void hideOverlay() {

        // 1 - Rimuove tutti i componenti contenuti nell'overlay
        overlayArea.getChildren().clear();

        // 2 - Nasconde l'area e la esclude dal layout
        overlayArea.setVisible(false);
        overlayArea.setManaged(false);
    }


    /**
     * Mostra una finestra modale.
     */
    private void showModal(Node content) {

        Objects.requireNonNull(content);

        // 1 - Crea nuovo StackPane che funge da contenitore della finestra modale
        StackPane modalContainer = new StackPane();

        // 2 - Imposta il colore del background di modalContainer: sfondo nero trasparente al 45%
        modalContainer.getStyleClass().add("modal-container");

        // 3 - Imposta la dimensione del contenitore in modo da occupare tutta l'area disponibile
        modalContainer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // 4 - Impedisce agli eventi del mouse di raggiungere i componenti sottostanti
        modalContainer.setPickOnBounds(true);

        // 5 - Aggiunge il content della finestra modale all'interno di modalContainer
        modalContainer.getChildren().add(content);

        // 6 - Inserisce il componente ricevuto in modalArea, rimuovendo eventuali contenuti precedenti
        modalArea.getChildren().add(modalContainer);

        // 7 - Include l'area nel layout e la rende visibile
        modalArea.setManaged(true);
        modalArea.setVisible(true);
    }


    /**
     * Nasconde l'ultima finestra modale visualizzata.
     */
    private void hideModal() {

        // 1 - Recupera il numero di finestre modali attualmente presenti
        int numeroModali = modalArea.getChildren().size();

        // 2 - Se modalArea non contiene finestre modali, termina
        if (numeroModali == 0) {
            return;
        }

        // 3 - Se modalArea contiene finestre modali, rimuove l'ultima a essere stata inserita
        modalArea.getChildren().remove(numeroModali - 1);

        // 4 - Se è stata chiusa l'ultima finestra modale rimasta, nasconde l'area e la esclude dal layout
        if (modalArea.getChildren().isEmpty()) {
            modalArea.setVisible(false);
            modalArea.setManaged(false);
        }
    }


    /**
     * Rimuove tutte le finestre modali.
     */
    public void clearModals() {

        // 1 - Rimuove tutti i componenti contenuti nella modalArea
        modalArea.getChildren().clear();

        // 2 - Nasconde l'area e la esclude dal layout
        modalArea.setVisible(false);
        modalArea.setManaged(false);
    }


    /**
     * Visualizza una notifica temporanea.
     */
    public void showNotification(NotificationType type, String message) {

        Objects.requireNonNull(type);
        Objects.requireNonNull(message);

        // 1 - Crea una nuova componente Label
        Label notification = new Label(message);

        // 2 - Configurazione del testo della Label

        // Permette al testo di andare a capo quando supera la larghezza disponibile
        notification.setWrapText(true);
        // Imposta la larghezza massima del componente a 350 pixel
        notification.setMaxWidth(350);

        // 3 - Applica le classi CSS alla Label in funzione della tipologia
        notification.getStyleClass().add("notification");
        notification.getStyleClass().add("notification-" + type.name().toLowerCase());

        // 4 - Aggiunge la nuova notifica alla notificationArea
        notificationArea.getChildren().add(notification);

        // 5 - Crea una pausa di 4 secondi (non blocca l'esecuzione dell'applicazione)
        PauseTransition pause = new PauseTransition(
                Duration.seconds(4)
        );

        // 6 - Crea un'animazione di dissolvenza della durata di 300 millisecondi, applicata alla notifica
        FadeTransition fade = new FadeTransition(
                Duration.millis(300),
                notification
        );

        // 7 - Imposta l'opacità iniziale di notification all'inizio e al termine dell'animazione di dissolvenza
        fade.setFromValue(1);
        fade.setToValue(0);

        // 8 - Imposta che quando terminano i quattro secondi di attesa, parte l'animazione di dissolvenza
        pause.setOnFinished(event -> fade.play());

        // 9 - Imposta che quando termina l'animazione di dissolvenza, viene rimossa la notifica da notificationArea
        fade.setOnFinished(event ->
                notificationArea.getChildren().remove(notification)
        );

        // 10 - Avvia la pausa, dando inizio alla sequenza
        pause.play();
    }


    /**
     * Mostra la schermata di elaborazione.
     */
    public void showProcessing(Runnable operazione) {

        // 1 - Esegue showModal, creando un ProcessingOverlay da mostrare nell'interfaccia
        showModal(new ProcessingOverlay());

        // 2 - Crea una pausa di 100 millisecondi (non blocca l'esecuzione dell'applicazione)
        PauseTransition pause = new PauseTransition(Duration.millis(100));

        // 3 - Imposta che quando terminano i 100 millisecondi di attesa, viene eseguita operazione
        pause.setOnFinished(event -> operazione.run());

        // 4 - Avvia la pausa, dando inizio alla sequenza
        pause.play();
    }


    /**
     * Nasconde la schermata di elaborazione.
     */
    public void hideProcessing() {
        hideModal();
    }


    /**
     * Crea e gestisce una finestra FileChooser
     */
    public File showOpenFileDialog(
            String titolo,
            String descrizioneFiltro,
            String... estensioni
    ) {
        Objects.requireNonNull(titolo);
        Objects.requireNonNull(descrizioneFiltro);
        Objects.requireNonNull(estensioni);

        // 1 - Costruisce e inizializza lo stato di FileChooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(titolo);

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        descrizioneFiltro,
                        estensioni
                )
        );

        // 2 - Mostra la finestra di dialogo, e restituisce il file selezionato
        return fileChooser.showOpenDialog(stage);
    }
}
