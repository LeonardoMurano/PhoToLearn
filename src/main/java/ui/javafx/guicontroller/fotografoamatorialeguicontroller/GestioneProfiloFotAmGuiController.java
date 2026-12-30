package ui.javafx.guicontroller.fotografoamatorialeguicontroller;

import bean.presentazione.ProfiloBean;
import controller.gestioneprofilo.GestioneProfiloFotografoAmatoriale;
import javafx.scene.Node;
import ui.javafx.GuiController;
import ui.javafx.Navigator;
import ui.javafx.NotificationType;
import ui.javafx.view.fotografoamatorialeguiview.GestioneProfiloFotAmGuiView;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class GestioneProfiloFotAmGuiController implements GuiController {

    private final Navigator navigator;

    private final GestioneProfiloFotAmGuiView view;

    private GestioneProfiloFotografoAmatoriale gestioneProfiloController;

    // Riferimento al bean contenente le informazioni del profilo
    private ProfiloBean profiloBean;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    public GestioneProfiloFotAmGuiController(Navigator navigator) {

        this.navigator = Objects.requireNonNull(navigator);

        this.view = new GestioneProfiloFotAmGuiView();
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

        // 2 - Recupera e presenta le informazioni del profilo
        try {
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
        profiloBean = gestioneProfiloController.mostraInfoProfilo();

        // 2 - Formatta la data di nascita
        String dataNascitaFormattata =
                profiloBean.getDataNascita().format(DATE_FORMATTER);

        // 3 - Invoca il metodo per la presentazione del profilo
        view.mostraProfilo(
                profiloBean.getUsername(),
                profiloBean.getNome(),
                profiloBean.getCognome(),
                dataNascitaFormattata,
                profiloBean.getEmail(),
                this::mostraModificaProfilo
        );
    }


    // -------------------- MODIFICA PROFILO --------------------

    private void mostraModificaProfilo() {

        view.mostraModificaProfilo(
                profiloBean.getNome(),
                profiloBean.getCognome(),
                profiloBean.getDataNascita(),
                this::aggiornaProfilo,
                this::mostraProfiloCorrente
        );
    }


    private void aggiornaProfilo(
            String nome,
            String cognome,
            java.time.LocalDate dataNascita,
            String password
    ) {

        // 1 - Mantiene la password attuale se il campo è vuoto
        if (password.isBlank()) {
            password = profiloBean.getPassword();
        }

        // 2 - Costruisce il nuovo ProfiloBean
        ProfiloBean modificheBean = new ProfiloBean(
                profiloBean.getUsername(),
                nome,
                cognome,
                dataNascita,
                profiloBean.getEmail(),
                password
        );

        // 3 - Esegue l'aggiornamento del profilo
        navigator.showProcessing(() -> {

            try {

                gestioneProfiloController.aggiornaProfilo(modificheBean);

                // Aggiorna il riferimento al bean corrente
                profiloBean = modificheBean;

                mostraNotifica(
                        NotificationType.SUCCESS,
                        "Profilo aggiornato con successo!"
                );

                // 4 - Torna alla visualizzazione del profilo aggiornato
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


    private void mostraProfiloCorrente() {

        String dataNascitaFormattata =
                profiloBean.getDataNascita().format(DATE_FORMATTER);

        view.mostraProfilo(
                profiloBean.getUsername(),
                profiloBean.getNome(),
                profiloBean.getCognome(),
                dataNascitaFormattata,
                profiloBean.getEmail(),
                this::mostraModificaProfilo
        );
    }


    // -------------------- UTILITA' --------------------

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
