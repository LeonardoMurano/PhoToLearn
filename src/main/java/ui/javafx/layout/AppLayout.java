package ui.javafx.layout;

import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/**
 * Componente che assembla le diverse parti dell'interfaccia
 * e definisce la struttura grafica comune dell'applicazione.
 */
public class AppLayout {

    // Contenitore principale dell'interfaccia
    // BorderPane consente di suddividere l'interfaccia in 5 regioni (TOP, CENTER, BOTTOM, LEFT, RIGHT)
    private final BorderPane root;

    // Componenti dell'interfaccia
    private final AppHeader header;
    private final AppNavigationBar navigationBar;

    private final StackPane contentArea;


    public AppLayout(
            Runnable onDashboard,
            Runnable onProfilo,
            Runnable onStudio,
            Runnable onEsci
    ) {

        // 1 - Creazione componenti

        root = new BorderPane();
        root.getStyleClass().add("app-root");

        header = new AppHeader();

        navigationBar = new AppNavigationBar(
                onDashboard,
                onProfilo,
                onStudio,
                onEsci
        );

        contentArea = new StackPane();

        // 2 - Configurazione contenitore centrale

        contentArea.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        // 3 - Associazione componenti al layout

        root.setTop(header);
        root.setCenter(contentArea);
        root.setBottom(navigationBar);

        // 4 - Modalità iniziale

        aggiornaLayout(
                LayoutMode.AUTHENTICATION,
                AppSection.AUTHENTICATION
        );
    }

    /**
     * Restituisce il componente radice del layout
     */
    public Node getRoot() {
        return root;
    }

    /**
     * Sostituisce il contenuto centrale del layout senza modificare il resto dell'interfaccia
     */
    public void mostraContenuto(Node contenuto) {
        Objects.requireNonNull(contenuto);
        contentArea.getChildren().setAll(contenuto);
    }


    /**
     * Aggiorna lo stato generale del layout
     */
    public void aggiornaLayout(
            LayoutMode modalita,
            AppSection sezione
    ) {

        Objects.requireNonNull(modalita);
        Objects.requireNonNull(sezione);

        // 1 - Aggiornamento dell'header del layout
        header.aggiornaSezione(sezione);

        // 2 - Aggiornamento della navigationBar del layout
        navigationBar.aggiornaModalita(modalita);
        navigationBar.aggiornaSezione(sezione);
    }
}