package ui.javafx.view.incommonguiview;

import bean.presentazione.TipologiaProfiloBean;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import ui.javafx.components.AppLabel;
import ui.javafx.components.AppSubtitle;
import ui.javafx.components.AppTitle;

import java.util.Objects;

public class DashboardGuiView {

    private final VBox root;

    public DashboardGuiView() {

        // 1 - Configurazione contenitore principale
        root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));
        root.setMaxWidth(1100);

        // 2 - Creazione intestazione
        AppTitle titolo = new AppTitle("Bentornato in PhoToLearn!");

        AppLabel introduzione = new AppLabel(
                "La piattaforma dedicata alla fotografia, "
                        + "dove appassionati e professionisti possono "
                        + "condividere conoscenze ed esperienze."
        );
        introduzione.setWrapText(false);
        introduzione.setMinWidth(Region.USE_PREF_SIZE);
        introduzione.setMaxWidth(Double.MAX_VALUE);
        introduzione.setAlignment(Pos.CENTER);
        introduzione.setTextAlignment(TextAlignment.CENTER);

        VBox intestazione = new VBox(12, titolo, introduzione);
        intestazione.setAlignment(Pos.CENTER);

        // 3 - Associazione componenti
        root.getChildren().add(intestazione);
    }

    /**
     * Configura il contenuto della dashboard in base alla tipologia di profilo.
     */
    public void mostraDashboard(TipologiaProfiloBean.Tipologia tipologia) {

        Objects.requireNonNull(tipologia);

        // 1 - Creazione dei riquadri informativi
        HBox riquadri = new HBox(20);
        riquadri.setAlignment(Pos.CENTER);
        riquadri.setFillHeight(true);
        riquadri.setMaxWidth(Double.MAX_VALUE);

        if (tipologia == TipologiaProfiloBean.Tipologia.FOTOGRAFO_AMATORIALE) {

            VBox gestioneProfilo = creaRiquadro(
                    "Gestione profilo",
                    "Visualizza e modifica le tue informazioni personali.",
                    "Mantieni aggiornati i dati del tuo account."
            );

            VBox studioFotografia = creaRiquadro(
                    "Studia fotografia",
                    "Esplora i profili dei fotografi professionisti.",
                    "Consulta le loro fotografie e richiedi spiegazioni.",
                    "Attiva le notifiche per rimanere aggiornato sulle nuove fotografie."
            );

            riquadri.getChildren().addAll(gestioneProfilo, studioFotografia);

        } else {

            VBox gestioneProfilo = creaRiquadro(
                    "Gestione profilo",
                    "Visualizza e modifica le tue informazioni personali.",
                    "Gestisci la descrizione del profilo, le tematiche e le fotografie."
            );

            VBox studioFotografia = creaRiquadro(
                    "Insegna fotografia",
                    "Consulta le conversazioni avviate dai fotografi amatoriali.",
                    "Leggi le richieste di spiegazione e rispondi ai messaggi ricevuti."
            );

            riquadri.getChildren().addAll(gestioneProfilo, studioFotografia);
        }

        // 2 - Creazione messaggio conclusivo
        AppSubtitle suggerimento = new AppSubtitle(
                "Utilizza la barra di navigazione inferiore "
                        + "per accedere alle funzionalità della piattaforma."
        );
        suggerimento.setWrapText(true);

        // 3 - Aggiornamento contenuto
        root.getChildren().addAll(riquadri, suggerimento);
    }

    /**
     * Crea un riquadro informativo con titolo e descrizioni.
     */
    private VBox creaRiquadro(String titolo, String... descrizioni) {

        // 1 - Creazione titolo
        AppSubtitle sottotitolo = new AppSubtitle(titolo);

        // 2 - Creazione descrizioni
        VBox contenuto = new VBox(12);

        for (String descrizione : descrizioni) {
            AppLabel testo = new AppLabel("• " + descrizione);
            testo.setWrapText(true);
            contenuto.getChildren().add(testo);
        }

        // 3 - Configurazione riquadro
        VBox riquadro = new VBox(18);
        riquadro.setPadding(new Insets(25));
        riquadro.setAlignment(Pos.TOP_LEFT);
        riquadro.setPrefWidth(450);
        riquadro.setMinWidth(0);
        riquadro.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(riquadro, javafx.scene.layout.Priority.ALWAYS);

        riquadro.getStyleClass().add("dashboard-card");

        // 4 - Associazione componenti
        riquadro.getChildren().addAll(sottotitolo, contenuto);

        return riquadro;
    }

    /**
     * Restituisce il nodo radice della schermata.
     */
    public Node getRoot() {
        return root;
    }
}
