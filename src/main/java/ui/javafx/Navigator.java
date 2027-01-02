package ui.javafx;

import bean.presentazione.TipologiaProfiloBean;
import context.UserSessionContext;
import controller.session.SessionController;
import javafx.application.Platform;
import ui.javafx.guicontroller.fotografoamatorialeguicontroller.GestioneProfiloFotAmGuiController;
import ui.javafx.guicontroller.fotografoprofessionistaguicontroller.GestioneProfiloFotProGuiController;
import ui.javafx.guicontroller.incommonguicontroller.DashboardGuiController;
import ui.javafx.layout.AppLayout;
import ui.javafx.layout.AppSection;
import ui.javafx.layout.LayoutMode;

import java.io.File;
import java.util.Objects;

/**
 * Classe responsabile della navigazione tra le viste JavaFX.
 */
public class Navigator {

    // Riferimento al GuiManager
    private final GuiManager guiManager;

    // Riferimento al layout principale dell'applicazione
    private final AppLayout appLayout;

    // Riferimento al controller grafico della vista attualmente visualizzata
    private GuiController currentGuiController;

    // Riferimento al SessionController
    private final SessionController sessionController;


    public Navigator(
            GuiManager guiManager,
            SessionController sessionController
    ) {

        this.guiManager = Objects.requireNonNull(guiManager);
        this.sessionController = Objects.requireNonNull(sessionController);

        // Creazione del layout principale e associazione delle callback
        appLayout = new AppLayout(
                this::vaiAllaDashboard,
                this::vaiAlProfilo,
                this::vaiAlloStudioFotografia,
                Platform::exit
        );
    }


    /**
     * Avvia il flusso di navigazione mostrando la prima vista.
     */
    public void start(GuiController initialController) {

        Objects.requireNonNull(initialController);

        // 1 - Inserisce il layout principale nella finestra
        guiManager.setView(appLayout.getRoot());

        // 2 - Mostra la prima vista in modalità autenticazione
        navigateTo(
                initialController,
                LayoutMode.AUTHENTICATION,
                AppSection.AUTHENTICATION
        );
    }


    /**
     * Sostituisce la vista attualmente visualizzata.
     */
    public void navigateTo(
            GuiController nextController,
            LayoutMode modalita,
            AppSection sezione
    ) {

        Objects.requireNonNull(nextController);
        Objects.requireNonNull(modalita);
        Objects.requireNonNull(sezione);

        // 1 - Arresta il controller della vista corrente
        if (currentGuiController != null) {
            currentGuiController.stop();
        }

        // 2 - Rimuove eventuali elementi temporanei
        guiManager.clearModals();
        guiManager.hideOverlay();

        // 3 - Imposta il nuovo controller come corrente
        currentGuiController = nextController;

        // 4 - Aggiorna il layout principale
        appLayout.aggiornaLayout(modalita, sezione);

        // 5 - Visualizza la nuova vista nell'area centrale
        appLayout.mostraContenuto(nextController.getView());

        // 6 - Avvia il nuovo controller
        nextController.start();
    }


    /**
     * Metodi richiamati dai pulsanti della barra di navigazione.
     */

    private void vaiAllaDashboard() {

        DashboardGuiController controller =
                new DashboardGuiController(this);

        navigateTo(
                controller,
                LayoutMode.AUTHENTICATED,
                AppSection.DASHBOARD
        );
    }


    private void vaiAlProfilo() {

        TipologiaProfiloBean tipologiaProfilo =
                getSessionContext().getUserRoleBean();

        switch (tipologiaProfilo.getTipologia()) {

            case FOTOGRAFO_AMATORIALE -> {

                GestioneProfiloFotAmGuiController controller =
                        new GestioneProfiloFotAmGuiController(this);

                navigateTo(
                        controller,
                        LayoutMode.AUTHENTICATED,
                        AppSection.PROFILE
                );
            }

            case FOTOGRAFO_PROFESSIONISTA -> {
                GestioneProfiloFotProGuiController controller =
                        new GestioneProfiloFotProGuiController(this);

                navigateTo(
                        controller,
                        LayoutMode.AUTHENTICATED,
                        AppSection.PROFILE
                );
            }
        }
    }


    private void vaiAlloStudioFotografia() {
        throw new UnsupportedOperationException(
                "Navigazione allo Studio della fotografia non ancora implementata."
        );
    }


    /**
     * Mostra la schermata di elaborazione ed esegue l'operazione al termine della pausa.
     */
    public void showProcessing(Runnable operazione) {
        guiManager.showProcessing(operazione);
    }


    /**
     * Nasconde la schermata di elaborazione.
     */
    public void hideProcessing() {
        guiManager.hideProcessing();
    }


    /**
     * Mostra una notifica temporanea.
     */
    public void showNotification(NotificationType type, String message) {
        guiManager.showNotification(type, message);
    }


    /**
     * Mostra una finestra di dialogo.
     */
    public File showOpenFileDialog(
            String titolo,
            String descrizioneFiltro,
            String... estensioni
    ) {
        return guiManager.showOpenFileDialog(
                titolo,
                descrizioneFiltro,
                estensioni
        );
    }


    //metodo che restituisce il controller di sessione
    public SessionController getSessionController() { return sessionController; }

    //metodo che restituisce la sessione utente corrente
    public UserSessionContext getSessionContext() { return sessionController.getSession(); }
}

