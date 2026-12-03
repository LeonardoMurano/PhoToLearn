package controller.session;

import bean.LoginBean;
import bean.RegistrazioneBean;
import context.UserSessionContext;
import model.UtenteRegistrato;

import java.sql.SQLException;

//controller applicativo degli eventi di sessione: login, logout, registrazione
public class SessionController {

    //riferimento a oggetto istanza di UserSessionContext
    private UserSessionContext session;


    //metodo che verifica se un utente è autenticato
    public boolean isAuthenticated() {
        return session != null;
    }

    //metodo che coordina la creazione di una nuova sessione
    public void login(LoginBean loginBean) throws SQLException {
        //autentica l'utente e recupera il suo profilo
        LoginController loginController = new LoginController();
        UtenteRegistrato profilo = loginController.login(loginBean);

        //crea la nuova sessione
        startSession(profilo);
    }

    //metodo che coordina la creazione di un nuovo profilo, al termine della quale crea una nuova sessione
    public void registrazione(RegistrazioneBean registrazioneBean) throws SQLException {
        //crea un nuovo profilo utente
        RegistrazioneController registrazioneController = new RegistrazioneController();
        UtenteRegistrato profilo = registrazioneController.registrazione(registrazioneBean);

        //crea la nuova sessione
        startSession(profilo);
    }



    //metodo che crea una nuova istanza di UserSessionContext
    public void startSession(UtenteRegistrato profilo) {
        //se esiste una sessione, la termina
        if (session != null) {
            session.terminate();
        }
        //assegna a session il riferimento al nuovo oggetto UserSessionContext
        session = new UserSessionContext(profilo);
    }

    //metodo che restituisce il riferimento all'istanza di UserSessionContext
    public UserSessionContext getSession() {
        //verifica se esiste una sessione utente
        if (session == null) {
            throw new IllegalStateException("Nessun utente autenticato");
        }

        //restituisce il riferimento alla sessione
        return session;
    }


    //metodo che gestisce la disconnessione dell'utente
    public void logout() {                  //SARA' INVOCATA SU RICHIESTA DI LOGOUT

        //se esiste una sessione, la termina e assegna alla variabile session il riferimento a null
        if (session != null) {
            session.terminate();
            session = null;
        }
    }
}
