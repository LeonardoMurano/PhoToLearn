package ui.cli.cliView;

import Controller.session.SessionController;
import bean.LoginBean;

import java.util.List;


//view inerente operazioni di autenticazione (login, registrazione)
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

        //richiede in input username e password
        String username = reader.readString("Inserire il proprio nome utente: ");
        String password = reader.readString("Inserire la propria password: ");

        //incapsula (username; password) in LoginBean
        LoginBean loginBean = new LoginBean(username, password);

        try {
            //invoca l'esecuzione del login
            sessionController.login(loginBean);
            printer.printSuccess("Login successful");
            //restituisce DashboardCli
            return new DashboardCli();
        } catch (Exception ex) {
            //stampa a schermo messaggio di errore
            printer.printException("Errore nel login: ", ex);
            //restituisce AuthenticationCliView, per consentire di tentare nuovamente il login
            return this;
        }
    }


    private CliView register() {
        //STUB
        return this;
    }
}
