package context;

import boundary.EmailBoundary;
import controller.session.SessionController;
import jakartamailservice.JakartaMailEmailBoundary;

//classe con responsabilità di rappresentazione delle componenti condivise del sistema
//le componenti rappresentate da ApplicationContext hanno ciclo di vita uguale all'esecuzione dell'applicazione
public class ApplicationContext {

    // Riferimento al controller responsabile della gestione della sessione utente
    private final SessionController sessionController;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio di posta elettronica
    private final EmailBoundary emailBoundary;


    // Costruttore ApplicationContext
    public ApplicationContext() {

        // Crea l'istanza concreta di boundary per la gestione delle interazioni con il servizio di posta elettronica
        this.emailBoundary = new JakartaMailEmailBoundary();
        // Crea il controller per la gestione della sessione e ne assegna il riferimento a this.sessionController
        this.sessionController = new SessionController(emailBoundary);

    }


    // getter del riferimento al SessionController
    public SessionController getSessionController() {
        return sessionController;
    }

    // getter del riferimento all'EmailBoundary
    public EmailBoundary getEmailBoundary() {return emailBoundary;}
}
