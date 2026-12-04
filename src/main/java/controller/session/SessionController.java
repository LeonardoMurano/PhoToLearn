package controller.session;

import bean.LoginBean;
import bean.RegistrazioneBean;
import boundary.EmailBoundary;
import context.UserSessionContext;
import model.UtenteRegistrato;

import java.sql.SQLException;

//controller applicativo degli eventi di sessione: login, logout, iniziaRegistrazione
public class SessionController {

    //riferimento a istanza di UserSessionContext
    private UserSessionContext session;
    //riferimento a istanza concreta di EmailBoundary
    private final EmailBoundary emailBoundary;
    //riferimento a istanza di registrazioneController (riassegnato a ogni nuova Registrazione)
    private RegistrazioneController registrazioneController;

    public SessionController(EmailBoundary emailBoundary) {
        this.emailBoundary = emailBoundary;
    }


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

    //metodo che coordina la creazione di un nuovo profilo
    public void iniziaRegistrazione(RegistrazioneBean registrazioneBean) throws SQLException {

        //riassegnazione del riferimento RegistrazioneController
        registrazioneController = new RegistrazioneController(emailBoundary);
        //invoca la creazione di un nuovo profilo
        registrazioneController.iniziaRegistrazione(registrazioneBean);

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
