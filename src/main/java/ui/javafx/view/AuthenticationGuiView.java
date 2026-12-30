package ui.javafx.view;

import bean.presentazione.TipologiaProfiloBean;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import ui.javafx.components.*;

import java.time.LocalDate;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AuthenticationGuiView {

    private final VBox root;

    private AppTextField usernameField;
    private AppPasswordField passwordField;

    private AppTextField nomeField;
    private AppTextField cognomeField;
    private AppTextField emailField;

    private AppDatePicker dataNascitaPicker;

    private AppRadioButton amatorialeRadio;
    private AppRadioButton professionistaRadio;

    private AppTextField tokenField;

    private AppErrorLabel messaggioErrore;


    public AuthenticationGuiView() {

        // Crea un contenitore verticale
        root = new VBox();
        // Dispone i componenti figli al centro del contenitore, sia orizzontalmente sia verticalmente
        root.setAlignment(Pos.CENTER);
        // Imposta uno spazio interno di 40 pixel su tutti e quattro i lati
        root.setPadding(new Insets(40));
        // Stabilisce che il contenitore non possa superare una larghezza di 400 pixel
        root.setMaxWidth(400);
    }


    /**
     * Restituisce il componente visuale radice della vista.
     */
    public Node getRoot() {
        return root;
    }


    /**
     * Mostra la schermata iniziale di autenticazione.
     */
    public void mostraSchermataIniziale(
            Runnable onLogin,
            Runnable onRegister
    ) {
        Objects.requireNonNull(onLogin);
        Objects.requireNonNull(onRegister);

        // 1 - Creazione elementi grafici

        AppSubtitle sottotitolo = new AppSubtitle("Benvenuto in PhoToLearn");

        // 2 - Creazione pulsanti

        AppButton accediButton = new AppButton("Accedi");
        AppButton registratiButton = new AppButton("Registrati");

        accediButton.setMaxWidth(Double.MAX_VALUE);
        registratiButton.setMaxWidth(Double.MAX_VALUE);

        // 3 - Setting azione da svolgere al click di un pulsante

        accediButton.setOnAction(event -> onLogin.run());
        registratiButton.setOnAction(event -> onRegister.run());

        // 4 - Associazione di tutte le componenti al contenitore root, rimuovendo eventuali elementi precedenti
        root.getChildren().setAll(
                sottotitolo,
                accediButton,
                registratiButton
        );

        // 5 - Imposta 15 pixel di spazio (verticalmente) tra le varie componenti di root
        root.setSpacing(15);
    }


    public void mostraLogin(
            BiConsumer<String, String> onLogin,
            Runnable onIndietro
    ) {
        Objects.requireNonNull(onLogin);
        Objects.requireNonNull(onIndietro);

        // 1 - Creazione elementi grafici

        AppTitle titolo = new AppTitle("Accedi");

        usernameField = new AppTextField();
        usernameField.setPromptText("Nome utente");

        passwordField = new AppPasswordField();
        passwordField.setPromptText("Password");

        // 2 - Creazione AppErrorLabel (vuota, non visibile e non considerata nel layout)
        inizializzaMessaggioErrore();

        // 3 - Creazione pulsanti

        AppButton accediButton = new AppButton("Accedi");
        AppButton indietroButton = new AppButton("Indietro");

        accediButton.setMaxWidth(Double.MAX_VALUE);
        indietroButton.setMaxWidth(Double.MAX_VALUE);

        // 4 - Setting azione da svolgere al click di un pulsante

        accediButton.setOnAction(event ->
                onLogin.accept(
                        usernameField.getText(),
                        passwordField.getText()
                )
        );

        indietroButton.setOnAction(event -> onIndietro.run());

        // 5 - Associazione di tutte le componenti al contenitore root, rimuovendo eventuali elementi precedenti
        root.getChildren().setAll(
                titolo,
                usernameField,
                passwordField,
                messaggioErrore,
                accediButton,
                indietroButton
        );

        // 6 - Imposta 15 pixel di spazio (verticalmente) tra le varie componenti di root
        root.setSpacing(15);
    }


    @FunctionalInterface
    public interface RegistrazioneCallback {

        void onRegistrazione(
                TipologiaProfiloBean.Tipologia tipologia,
                String username,
                String password,
                String nome,
                String cognome,
                String email,
                LocalDate dataNascita
        );
    }


    public void mostraRegistrazione(
            RegistrazioneCallback onRegistrazione,
            Runnable onIndietro
    ) {
        Objects.requireNonNull(onRegistrazione);
        Objects.requireNonNull(onIndietro);

        // 1 - Creazione elementi grafici

        AppTitle titolo = new AppTitle("Registrazione");

        // 2 - Creazione pulsanti di selezione del ruolo

        amatorialeRadio = new AppRadioButton("Fotografo amatoriale");
        professionistaRadio = new AppRadioButton("Fotografo professionista");

        ToggleGroup gruppoRuolo = new ToggleGroup();

        amatorialeRadio.setToggleGroup(gruppoRuolo);
        professionistaRadio.setToggleGroup(gruppoRuolo);

        amatorialeRadio.setSelected(true);

        // 3 - Creazione campi di testo per l'inserimento dei dati personali

        usernameField = new AppTextField();
        usernameField.setPromptText("Nome utente");

        passwordField = new AppPasswordField();
        passwordField.setPromptText("Password");

        nomeField = new AppTextField();
        nomeField.setPromptText("Nome");

        cognomeField = new AppTextField();
        cognomeField.setPromptText("Cognome");

        emailField = new AppTextField();
        emailField.setPromptText("Email");

        dataNascitaPicker = new AppDatePicker();
        dataNascitaPicker.setPromptText("Data di nascita");
        dataNascitaPicker.setMaxWidth(Double.MAX_VALUE);

        // 4 - Creazione AppErrorLabel (vuota, non visibile e non considerata nel layout)
        inizializzaMessaggioErrore();

        // 5 - Creazione pulsanti

        AppButton registratiButton = new AppButton("Registrati");
        AppButton indietroButton = new AppButton("Indietro");

        registratiButton.setMaxWidth(Double.MAX_VALUE);
        indietroButton.setMaxWidth(Double.MAX_VALUE);

        // 6 - Setting azione da svolgere al click di un pulsante

        registratiButton.setOnAction(event -> {

            TipologiaProfiloBean.Tipologia tipologia;

            if (amatorialeRadio.isSelected()) {
                tipologia = TipologiaProfiloBean.Tipologia.FOTOGRAFO_AMATORIALE;
            } else {
                tipologia = TipologiaProfiloBean.Tipologia.FOTOGRAFO_PROFESSIONISTA;
            }

            onRegistrazione.onRegistrazione(
                    tipologia,
                    usernameField.getText(),
                    passwordField.getText(),
                    nomeField.getText(),
                    cognomeField.getText(),
                    emailField.getText(),
                    dataNascitaPicker.getValue()
            );
        });

        indietroButton.setOnAction(event -> onIndietro.run());

        // 7 - Associazione di tutte le componenti al contenitore root, rimuovendo eventuali elementi precedenti
        root.getChildren().setAll(
                titolo,
                amatorialeRadio,
                professionistaRadio,
                usernameField,
                passwordField,
                nomeField,
                cognomeField,
                emailField,
                dataNascitaPicker,
                messaggioErrore,
                registratiButton,
                indietroButton
        );

        // 8 - Imposta 12 pixel di spazio (verticalmente) tra le varie componenti di root
        root.setSpacing(12);
    }


    public void mostraInserimentoToken(
            Consumer<String> onConferma,
            Runnable onIndietro
    ) {
        Objects.requireNonNull(onConferma);
        Objects.requireNonNull(onIndietro);

        // 1 - Creazione elementi grafici

        AppTitle titolo = new AppTitle("Verifica email");

        AppLabel descrizione = new AppLabel(
                "È stato inviato un codice di verifica al tuo indirizzo email."
        );
        descrizione.setWrapText(true);

        // 2 - Creazione campo di testo per l'inserimento del token
        tokenField = new AppTextField();
        tokenField.setPromptText("Inserire il token");

        // 3 - Creazione AppErrorLabel (vuota, non visibile e non considerata nel layout)
        inizializzaMessaggioErrore();

        // 4 - Creazione pulsanti

        AppButton confermaButton = new AppButton("Conferma");
        AppButton indietroButton = new AppButton("Indietro");

        confermaButton.setMaxWidth(Double.MAX_VALUE);
        indietroButton.setMaxWidth(Double.MAX_VALUE);

        // 5 - Setting azione da svolgere al click di un pulsante

        confermaButton.setOnAction(event ->
                onConferma.accept(tokenField.getText())
        );

        indietroButton.setOnAction(event -> onIndietro.run());

        // 6 - Associazione di tutte le componenti al contenitore root, rimuovendo eventuali elementi precedenti
        root.getChildren().setAll(
                titolo,
                descrizione,
                tokenField,
                messaggioErrore,
                confermaButton,
                indietroButton
        );

        // 7 - Imposta 15 pixel di spazio (verticalmente) tra le varie componenti di root
        root.setSpacing(15);
    }


    private void inizializzaMessaggioErrore() {

        messaggioErrore = new AppErrorLabel("");

        messaggioErrore.setVisible(false);
        messaggioErrore.setManaged(false);
    }


    public void mostraMessaggioErrore(String messaggio) {
        Objects.requireNonNull(messaggio);

        messaggioErrore.setText(messaggio);
        messaggioErrore.setVisible(true);
        messaggioErrore.setManaged(true);
    }
}
