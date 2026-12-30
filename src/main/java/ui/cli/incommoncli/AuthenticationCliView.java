package ui.cli.incommoncli;

import bean.presentazione.TipologiaProfiloBean;
import bean.presentazione.TokenBean;
import controller.session.SessionController;
import bean.presentazione.LoginBean;
import bean.presentazione.RegistrazioneBean;
import exception.InvalidInputException;
import model.Ruolo;
import ui.cli.AbstractCliView;
import ui.cli.CliView;

import java.time.LocalDate;
import java.util.List;


//view inerente operazioni di autenticazione (login, iniziaRegistrazione)
public class AuthenticationCliView extends AbstractCliView {

    private SessionController sessionController;


    @Override
    protected CliView render() {

        sessionController = engine.getSessionController();

        printer.printHeader("AUTENTICAZIONE");
        printer.printMenu(null, List.of("Accedi", "Registrati", "Esci"));
        int optionSelected = reader.readInt("Selezionare un'opzione: ", 1, 3);
        switch (optionSelected) {
            case 1 -> {
                return login();
            }
            case 2 -> {
                return register();
            }
            case 3 -> {
                return null; // Esci dall'app
            }
            default -> {
                return this;
            }
        }
    }


    private CliView login() {

        printer.printSubheading("LOGIN");

        //richiede in input username e password
        String username = reader.readString("Inserire il proprio nome utente: ");
        String password = reader.readString("Inserire la propria password: ");

        //costruzione LoginBean
        LoginBean loginBean = new LoginBean(username, password);

        try {
            //invoca l'esecuzione del login
            sessionController.login(loginBean);
            printer.printSuccess("Login completato con successo!");
            //restituisce DashboardCli
            return new DashboardCliView();
        } catch (Exception ex) {
            //stampa a schermo messaggio di errore
            printer.printException("Errore nel login: ", ex);
            //restituisce AuthenticationCliView, per consentire di tentare nuovamente il login
            return this;
        }
    }


    private CliView register() {

        printer.printSubheading("REGISTRAZIONE");

        // Selezione del ruolo con cui l'utente vuole registrarsi
        printer.printMenu(null, List.of("Fotografo amatoriale", "Fotografo professionista"));
        int roleSelected = reader.readInt("Selezionare il proprio ruolo: ", 1, 2);

        TipologiaProfiloBean.Tipologia tipologia = switch (roleSelected) {
            case 1 -> TipologiaProfiloBean.Tipologia.FOTOGRAFO_AMATORIALE;
            case 2 -> TipologiaProfiloBean.Tipologia.FOTOGRAFO_PROFESSIONISTA;
            default -> throw new InvalidInputException("Tipologia di profilo non valida");
        };

        // Acquisizione dei dati dell'utente
        String username = reader.readString("Inserire il nome utente: ");
        String password = reader.readString("Inserire la password: ");
        String nome = reader.readString("Inserire il nome: ");
        String cognome = reader.readString("Inserire il cognome: ");
        String email = reader.readString("Inserire l'email: ");
        LocalDate dataNascita = reader.readDate("Inserire la data di nascita (gg/MM/aaaa): ");

        // costruzione RegistrazioneBean
        RegistrazioneBean registrazioneBean = new RegistrazioneBean(
                tipologia,
                username,
                password,
                nome,
                cognome,
                email,
                dataNascita);

        printer.printInfo("Elaborazione della richiesta in corso...");
        try {
            //invoca l'esecuzione di iniziaRegistrazione
            sessionController.iniziaRegistrazione(registrazioneBean);
        } catch (Exception ex) {
            //stampa a schermo messaggio di errore
            printer.printException("Errore nella registrazione: ", ex);
            //restituisce AuthenticationCliView, per consentire di tentare nuovamente la registrazione
            return this;
        }

        // Acquisizione token
        printer.printSuccess("E' stato inviato un codice di verifica all'indirizzo email: " + email);
        String token = reader.readString("Inserire il token: ");

        //costruzione tokenBean
        TokenBean tokenBean = new TokenBean(token);

        printer.printInfo("Finalizzazione registrazione in corso...");
        try {
            //invoca l'esecuzione di concludiRegistrazione
            sessionController.concludiRegistrazione(tokenBean);
            printer.printSuccess("Registrazione completata con successo!");
            //restituisce DashboardCli
            return new DashboardCliView();
        } catch (Exception ex) {
            //stampa a schermo messaggio di errore
            printer.printException("Errore nella registrazione: ", ex);
            //restituisce AuthenticationCliView, per consentire di tentare nuovamente la registrazione
            return this;
        }

    }
}
