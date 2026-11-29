package ui.cli.cliView;

import Controller.session.SessionController;
import bean.LoginBean;
import ui.cli.cliController.AuthenticationCliController;

import java.util.List;


//view inerente operazioni di autenticazione (login, registrazione)
public class AuthenticationCliView extends AbstractCliView {

    private SessionController sessionController;


    @Override
    protected CliView render() {

        sessionController = engine.getSessionController();

        printer.printHeader("AUTENTICAZIONE");
        printer.printMenu(null, List.of("Accedi", "Registrati", "Esci"));
        int optionSelected = reader.readInt("Selezionare un'opzione: ", 1, 3));
        switch (optionSelected) {
            case 1 -> login();
            case 2 -> register();
            case 3 -> null; // Esci dall'app
            default -> this;
        };
    }


    private void login() {

        //richiede in input username e password
        String username = reader.readString("Inserire il proprio nome utente: ");
        String password = reader.readString("Inserire la propria password: ");

        //incapsula (username; password) in LoginBean
        LoginBean loginBean = new LoginBean(username, password);
        sessionController.login(loginBean);
    }


    private void register() {}
}
