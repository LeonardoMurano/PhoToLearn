package controller.session;

import bean.presentazione.LoginBean;
import bean.presentazione.RegistrazioneBean;
import bean.presentazione.TokenBean;
import boundary.EmailBoundary;
import context.UserSessionContext;
import dao.interfacce.credenziali.CredenzialiDAO;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;
import model.UtenteRegistrato;

//controller applicativo degli eventi di sessione: login, logout, iniziaRegistrazione
public class SessionController {

    //riferimento a istanza di UserSessionContext
    private UserSessionContext session;
    //riferimento a istanza concreta di EmailBoundary
    private final EmailBoundary emailBoundary;
    //riferimento a istanza di registrazioneController (riassegnato a ogni nuova Registrazione)
    private RegistrazioneController registrazioneController;
    //riferimento a istanze concrete di classi DAO utilizzate nell'autenticazione
    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;


    public SessionController(
            EmailBoundary emailBoundary,
            CredenzialiDAO credenzialiDAO,
            FotografoAmatorialeDAO fotografoAmatorialeDAO,
            FotografoProfessionistaDAO fotografoProfessionistaDAO,
            UtenteRegistratoDAO utenteRegistratoDAO) {

        this.emailBoundary = emailBoundary;
        this.credenzialiDAO = credenzialiDAO;
        this.fotografoAmatorialeDAO = fotografoAmatorialeDAO;
        this.fotografoProfessionistaDAO = fotografoProfessionistaDAO;
        this.utenteRegistratoDAO = utenteRegistratoDAO;
    }


    //metodo che verifica se un utente è autenticato
    public boolean isAuthenticated() {
        return session != null;
    }


    //metodo che coordina il login di un utente al sistema
    public void login(LoginBean loginBean) {
        //autentica l'utente e recupera il suo profilo
        LoginController loginController = new LoginController(
                credenzialiDAO,
                fotografoAmatorialeDAO,
                fotografoProfessionistaDAO
        );
        UtenteRegistrato profilo = loginController.login(loginBean);

        //crea una nuova sessione utente
        startSession(profilo);
    }


    //metodo che coordina la fase iniziale della procedura di registrazione di un nuovo utente nel sistema
    public void iniziaRegistrazione(RegistrazioneBean registrazioneBean) {

        //assegnazione del riferimento a un nuovo oggetto RegistrazioneController
        registrazioneController = new RegistrazioneController(
                emailBoundary,
                credenzialiDAO,
                fotografoAmatorialeDAO,
                fotografoProfessionistaDAO,
                utenteRegistratoDAO
        );
        //invoca la creazione di un nuovo profilo
        registrazioneController.iniziaRegistrazione(registrazioneBean);
    }


    //metodo che coordina la conclusione della procedura di registrazione di un nuovo utente nel sistema
    public void concludiRegistrazione(TokenBean tokenBean) {

        if (registrazioneController == null) {
            throw new IllegalStateException("Nessuna registrazione in corso");
        }

        // conclude la registrazione
        UtenteRegistrato profilo = registrazioneController.concludiRegistrazione(tokenBean);

        //crea una nuova sessione utente
        startSession(profilo);

        //resetta il riferimento a registrazioneController
        registrazioneController = null;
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
