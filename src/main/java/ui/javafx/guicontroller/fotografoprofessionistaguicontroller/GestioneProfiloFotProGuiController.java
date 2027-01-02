package ui.javafx.guicontroller.fotografoprofessionistaguicontroller;

import bean.presentazione.*;
import controller.gestioneprofilo.GestioneProfiloFotografoProfessionista;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ui.javafx.GuiController;
import ui.javafx.Navigator;
import ui.javafx.NotificationType;
import ui.javafx.components.AppButton;
import ui.javafx.components.AppSubtitle;
import ui.javafx.components.AppTitle;
import ui.javafx.view.fotografoprofessionistaguiview.FotografiaViewData;
import ui.javafx.view.fotografoprofessionistaguiview.GestioneProfiloFotProGuiView;
import ui.javafx.view.fotografoprofessionistaguiview.ModificaProfiloFotografoProfessionistaViewData;
import ui.javafx.view.fotografoprofessionistaguiview.ProfiloFotografoProfessionistaViewData;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Set;

public class GestioneProfiloFotProGuiController implements GuiController {

    private final Navigator navigator;

    private final GestioneProfiloFotProGuiView view;

    private GestioneProfiloFotografoProfessionista gestioneProfiloController;

    // Riferimento al bean contenente le informazioni del profilo
    private ProfiloFotografoProfessionistaBean profiloBean;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");


    public GestioneProfiloFotProGuiController(Navigator navigator) {

        this.navigator = Objects.requireNonNull(navigator);

        this.view = new GestioneProfiloFotProGuiView();
    }


    @Override
    public Node getView() {
        return view.getRoot();
    }


    @Override
    public void start() {

        // 1 - Crea il controller applicativo dello UC
        gestioneProfiloController =
                navigator.getSessionContext().createGestioneProfiloController();

        try {
            // 2 - Recupera e presenta le informazioni del profilo
            mostraProfilo();

        } catch (Exception ex) {
            mostraNotifica(
                    NotificationType.ERROR,
                    recuperaMessaggioErrore(
                            ex,
                            "Impossibile recuperare le informazioni del profilo."
                    )
            );
        }
    }


    @Override
    public void stop() {
        // Non sono necessarie operazioni di pulizia
    }


    // -------------------- VISUALIZZAZIONE PROFILO --------------------

    private void mostraProfilo() {

        // 1 - Recupera le informazioni del profilo
        ProfiloBean risultato =
                gestioneProfiloController.mostraInfoProfilo();

        // 2 - Verifica se l'istanza concreta di ProfiloBean è ProfiloFotografoProfessionistaBean
        if (!(risultato instanceof ProfiloFotografoProfessionistaBean profilo)) {
            throw new IllegalStateException(
                    "Le informazioni recuperate non appartengono a un fotografo professionista."
            );
        }

        profiloBean = profilo;

        // 3 - Invoca il metodo per costruire il record di dati da presentare
        mostraProfiloCorrente();
    }


    private void mostraProfiloCorrente() {

        // 1 - Costruisce record ProfiloFotografoProfessionistaViewData
        ProfiloFotografoProfessionistaViewData dati =
                new ProfiloFotografoProfessionistaViewData(
                        profiloBean.getUsername(),
                        profiloBean.getNome(),
                        profiloBean.getCognome(),
                        profiloBean.getDataNascita().format(DATE_FORMATTER),
                        profiloBean.getEmail(),
                        profiloBean.getDescrizioneProfilo(),
                        profiloBean.getTematiche()
                );

        // 2 - Invoca il metodo per la presentazione del profilo
        view.mostraProfilo(
                dati,
                this::mostraModificaProfilo,
                this::mostraGestioneFotografie
        );
    }


    // -------------------- MODIFICA PROFILO --------------------

    private void mostraModificaProfilo() {

        // 1 - Invoca metodo che restituisce le tematiche disponibili
        Set<String> tematicheDisponibili =
                gestioneProfiloController.tematicheToBean().getTematiche();

        // 2 - Costruisce record ModificaProfiloFotografoProfessionistaViewData
        ModificaProfiloFotografoProfessionistaViewData dati =
                new ModificaProfiloFotografoProfessionistaViewData(
                        profiloBean.getNome(),
                        profiloBean.getCognome(),
                        profiloBean.getDataNascita(),
                        profiloBean.getDescrizioneProfilo(),
                        tematicheDisponibili,
                        profiloBean.getTematiche()
                );

        // Invoca il metodo per presentare la schermata di modifica del profilo
        view.mostraModificaProfilo(
                dati,
                this::aggiornaProfilo,
                this::mostraProfiloCorrente
        );
    }


    private void aggiornaProfilo(
            String nome,
            String cognome,
            java.time.LocalDate dataNascita,
            String descrizioneProfilo,
            Set<String> tematiche,
            String password
    ) {

        // 1 - Mantiene la password attuale se il campo è vuoto
        if (password.isBlank()) {
            password = profiloBean.getPassword();
        }

        // 2 - Costruisce il nuovo ProfiloBean
        ProfiloBean modificheComuniBean = new ProfiloBean(
                profiloBean.getUsername(),
                nome,
                cognome,
                dataNascita,
                profiloBean.getEmail(),
                password
        );

        // 3 - Costruisce il nuovo ProfiloFotografoProfessionistaBean (che estende ProfiloBean)
        ProfiloFotografoProfessionistaBean modificheBean =
                new ProfiloFotografoProfessionistaBean(
                        modificheComuniBean,
                        descrizioneProfilo,
                        tematiche
                );

        // 4 - Esegue l'aggiornamento del profilo
        navigator.showProcessing(() -> {
            try {
                gestioneProfiloController.aggiornaProfilo(modificheBean);

                // Aggiorna il riferimento al bean corrente
                profiloBean = modificheBean;

                mostraNotifica(
                        NotificationType.SUCCESS,
                        "Profilo aggiornato con successo!"
                );

                // 5 - Torna alla visualizzazione del profilo aggiornato
                mostraProfiloCorrente();

            } catch (Exception ex) {
                mostraNotifica(
                        NotificationType.ERROR,
                        recuperaMessaggioErrore(
                                ex,
                                "Impossibile aggiornare il profilo."
                        )
                );

            } finally {
                navigator.hideProcessing();
            }
        });
    }


    // -------------------- GESTIONE FOTOGRAFIE --------------------

    private void mostraGestioneFotografie() {

        try {
            // 1 - Inizializza il caso d'uso estensivo
            gestioneProfiloController.iniziaGestioneFotografieProfilo();

            // 2 - Presenta la schermata di gestione fotografie
            view.mostraGestioneFotografie(
                    this::mostraAggiuntaFotografia,
                    this::mostraModificaFotografia,
                    this::mostraEliminazioneFotografia,
                    this::mostraProfiloCorrente
            );

        } catch (Exception ex) {
            mostraNotifica(
                    NotificationType.ERROR,
                    recuperaMessaggioErrore(
                            ex,
                            "Impossibile accedere alla gestione delle fotografie."
                    )
            );
        }
    }


    private void mostraAggiuntaFotografia() {

        view.mostraAggiuntaFotografia(
                this::selezionaFileFotografia,
                this::confermaAggiuntaFotografia,
                this::mostraGestioneFotografie
        );
    }


    private void selezionaFileFotografia() {

        // 1 - Invoca l'apertura di una finestra di dialogo, per la selezione di un File JPEG
        File fileSelezionato = navigator.showOpenFileDialog(
                "Seleziona una fotografia",
                "Immagini JPEG",
                "*.jpg", "*.JPG", "*.jpeg", "*.JPEG"
        );

        // 2 - Se non è stato selezionata alcun file, termina
        if (fileSelezionato == null) {
            return;
        }

        navigator.showProcessing(() -> {
            try {
                // 3 - Ricava il path del file selezionato e invoca metodo per il
                //     caricamento in memoria della fotografia selezionata

                PathnameBean pathnameBean =
                        new PathnameBean(fileSelezionato.getAbsolutePath());

                gestioneProfiloController.caricaFotografia(pathnameBean);

                // 4 - Aggiorna la View soltanto dopo il caricamento riuscito
                view.aggiornaFileSelezionato(fileSelezionato.getName());

            } catch (Exception ex) {
                mostraNotifica(
                        NotificationType.ERROR,
                        recuperaMessaggioErrore(
                                ex,
                                "Impossibile caricare la fotografia."
                        )
                );

            } finally {
                navigator.hideProcessing();
            }
        });
    }


    private void confermaAggiuntaFotografia(
            String luogo,
            String descrizione
    ) {

        // 1 - Creazione del bean con le informazioni facoltative
        InfoFacoltativeFotografiaBean infoFotografia =
                new InfoFacoltativeFotografiaBean(
                        luogo,
                        descrizione
                );

        // 2 - Completamento dell'aggiunta
        navigator.showProcessing(() -> {
            try {
                FotografiaBean fotografiaBean = gestioneProfiloController.completaCaricamentoFotografia(
                        infoFotografia
                );

                // 3 - Invio notifiche
                mostraNotifica(
                        NotificationType.SUCCESS,
                        "Fotografia aggiunta con successo!"
                );

                mostraNotifica(
                        NotificationType.INFO,
                        "E' stata inviata un'email a tutti i" +
                                " fotografi amatoriali che hanno attivato le notifiche."
                );

                // 4 - Mostra le informazioni della nuova fotografia aggiunta
                mostraFotografiaAggiunta(fotografiaBean);

            } catch (Exception ex) {
                mostraNotifica(
                        NotificationType.ERROR,
                        recuperaMessaggioErrore(
                                ex,
                                "Impossibile completare l'aggiunta della fotografia."
                        )
                );
            } finally {
                navigator.hideProcessing();
            }
        });
    }


    private void mostraFotografiaAggiunta(FotografiaBean fotografiaBean) {
        FotografiaViewData fotografiaViewData =
                convertiFotografia(fotografiaBean);

        view.mostraFotografia(
                fotografiaViewData,
                this::mostraGestioneFotografie
        );
    }


    private FotografiaViewData convertiFotografia(
            FotografiaBean fotografiaBean
    ) {
        Objects.requireNonNull(fotografiaBean);

        DatiExifBean datiExif = fotografiaBean.getDatiExifBean();

        return new FotografiaViewData(
                fotografiaBean.getNome(),
                fotografiaBean.getContenuto(),
                valoreDisponibile(fotografiaBean.getLuogoScatto()),
                valoreDisponibile(fotografiaBean.getDescrizioneFotografia()),
                datiExif.getData() != null
                        ? datiExif.getData().format(DATE_FORMATTER)
                        : "Non disponibile",
                datiExif.getOrario() != null
                        ? datiExif.getOrario().format(TIME_FORMATTER)
                        : "Non disponibile",
                valoreDisponibile(datiExif.getModelloFotocamera()),
                datiExif.getDiaframma() != null
                        ? "f/" + datiExif.getDiaframma().toPlainString()
                        : "Non disponibile",
                valoreDisponibile(datiExif.getTempoPosa()),
                datiExif.getIso() != null
                        ? datiExif.getIso().toString()
                        : "Non disponibile",
                datiExif.getOrientamento() != null
                        ? datiExif.getOrientamento()
                        : null
        );
    }


    private String valoreDisponibile(String valore) {

        if (valore == null || valore.isBlank()) {
            return "Non disponibile";
        } else {
            return valore;
        }
    }


    private void mostraModificaFotografia() {
        // Da implementare
    }


    private void mostraEliminazioneFotografia() {
        // Da implementare
    }


    // -------------------- COMPONENTI DI SUPPORTO --------------------

    private String recuperaMessaggioErrore(
            Exception ex,
            String messaggioDefault
    ) {
        String messaggio = ex.getMessage();

        if (messaggio == null || messaggio.isBlank()) {
            return messaggioDefault;
        }

        return messaggio;
    }

    private void mostraNotifica(NotificationType type, String message) {
        navigator.showNotification(type, message);
    }
}

