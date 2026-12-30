package ui.javafx.guicontroller;

import bean.presentazione.LoginBean;
import bean.presentazione.RegistrazioneBean;
import bean.presentazione.TipologiaProfiloBean;
import bean.presentazione.TokenBean;
import controller.session.SessionController;
import javafx.scene.Node;
import ui.javafx.GuiController;
import ui.javafx.GuiManager;
import ui.javafx.Navigator;
import ui.javafx.NotificationType;
import ui.javafx.layout.AppSection;
import ui.javafx.layout.LayoutMode;
import ui.javafx.view.AuthenticationGuiView;

import java.time.LocalDate;
import java.util.Objects;

public class AuthenticationGuiController implements GuiController {

    private final SessionController sessionController;
    private final Navigator navigator;

    private final AuthenticationGuiView view;


    public AuthenticationGuiController(
            SessionController sessionController,
            Navigator navigator
    ) {
        this.sessionController = Objects.requireNonNull(sessionController);
        this.navigator = Objects.requireNonNull(navigator);

        this.view = new AuthenticationGuiView();
    }


    @Override
    public Node getView() {
        return view.getRoot();
    }


    @Override
    public void start() {
        mostraSchermataIniziale();
    }

    @Override
    public void stop() {
        // Non sono necessarie operazioni di pulizia
    }


    private void mostraSchermataIniziale() {
        view.mostraSchermataIniziale(
                this::mostraLogin,
                this::mostraRegistrazione
        );
    }


    // -------------------- LOGIN --------------------

    private void mostraLogin() {
        view.mostraLogin(
                this::eseguiLogin,
                this::mostraSchermataIniziale
        );
    }


    private void eseguiLogin(String username, String password) {

        // 1 - Costruisce nuovo LoginBean
        LoginBean loginBean = new LoginBean(username, password);

        try {
            // 2 - Esegue il login al sistema
            sessionController.login(loginBean);

            mostraNotifica(
                    NotificationType.SUCCESS,
                    "Login completato con successo!"
            );

            // 3 - Invoca metodo per la presentazione della DashboardGuiView
            mostraDashboard();

        } catch (Exception ex) {
            mostraNotifica(
                    NotificationType.ERROR,
                    recuperaMessaggioErrore(ex, "Impossibile effettuare l'accesso.")
            );
        }
    }


    // -------------------- REGISTRAZIONE --------------------

    private void mostraRegistrazione() {
        view.mostraRegistrazione(
                this::iniziaRegistrazione,
                this::mostraSchermataIniziale
        );
    }


    private void iniziaRegistrazione(
            TipologiaProfiloBean.Tipologia tipologia,
            String username,
            String password,
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita
    ) {
        // 1 - Costruisce nuovo RegistrazioneBean
        RegistrazioneBean registrazioneBean = new RegistrazioneBean(
                tipologia,
                username,
                password,
                nome,
                cognome,
                email,
                dataNascita
        );

        navigator.showProcessing(() -> {
            try {
                // 2 - Esegue la registrazione al sistema
                sessionController.iniziaRegistrazione(registrazioneBean);

                // 3 - Invoca metodo per la presentazione della schermata di inserimento del token
                mostraInserimentoToken();

            } catch (Exception ex) {
                mostraNotifica(
                        NotificationType.ERROR,
                        recuperaMessaggioErrore(ex, "Impossibile avviare la registrazione.")
                );
            } finally {
                navigator.hideProcessing();
            }
        });
    }


    private void mostraInserimentoToken() {
        view.mostraInserimentoToken(
                this::concludiRegistrazione,
                this::mostraSchermataIniziale
        );
    }


    private void concludiRegistrazione(String token) {

        // 1 - Costruisce nuovo TokenBean
        TokenBean tokenBean = new TokenBean(token);

        navigator.showProcessing(() -> {
            try {
                // 2 - Esegue la fase conclusiva di registrazione al sistema
                sessionController.concludiRegistrazione(tokenBean);

                mostraNotifica(
                        NotificationType.SUCCESS,
                        "Registrazione completata con successo!"
                );

                // 3 - Invoca metodo per la presentazione della DashboardGuiView
                mostraDashboard();

            } catch (Exception ex) {
                mostraNotifica(
                        NotificationType.ERROR,
                        recuperaMessaggioErrore(ex, "Impossibile completare la registrazione.")
                );
            } finally {
                navigator.hideProcessing();
            }
        });
    }


    // -------------------- NAVIGAZIONE --------------------

    private void mostraDashboard() {

        // 1 - Costruisce un nuovo DashboardGuiController
        DashboardGuiController dashboardController =
                new DashboardGuiController(sessionController, navigator);

        // 2 - Invoca metodo di navigazione alla nuova view
        navigator.navigateTo(
                dashboardController,
                LayoutMode.AUTHENTICATED,
                AppSection.DASHBOARD
        );
    }


    // -------------------- UTILITA' --------------------

    /**
     * Recupera il messaggio associato all'eccezione intercettata, se esiste
     */
    private String recuperaMessaggioErrore(Exception ex, String messaggioDefault) {

        String messaggio = ex.getMessage();

        if (messaggio == null || messaggio.isBlank()) {
            return messaggioDefault;
        }

        return messaggio;
    }

    /**
     * Mostra una notifica all'utente.
     */
    private void mostraNotifica(NotificationType type, String message) {
        navigator.showNotification(type, message);
    }
}

