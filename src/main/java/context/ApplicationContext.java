package context;

import boundary.EmailBoundary;
import controller.session.SessionController;
import dao.DAOFactory;
import jakartamailservice.JakartaMailEmailBoundary;

/** Classe con responsabilità di rappresentazione delle componenti condivise del sistema.
 *  Le componenti rappresentate da ApplicationContext hanno ciclo di vita uguale all'esecuzione dell'applicazione
 */
public class ApplicationContext {

    // Riferimento al controller responsabile della gestione della sessione utente
    private final SessionController sessionController;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio di posta elettronica
    private final EmailBoundary emailBoundary;
    // Riferimento componente responsabile della creazione delle istanze concrete di classi DAO
    private final DAOFactory daoFactory;


    // Costruttore ApplicationContext
    public ApplicationContext() {

        // Crea l'istanza concreta di boundary per la gestione delle interazioni con il servizio di posta elettronica
        this.emailBoundary = new JakartaMailEmailBoundary();
        // Recupera il riferimento all'istanza di DaoFactory
        this.daoFactory = DAOFactory.getInstance();
        // Crea il controller per la gestione della sessione e ne assegna il riferimento a this.sessionController
        this.sessionController = new SessionController(
                emailBoundary,
                daoFactory.getCredenzialiDAO(),
                daoFactory.getFotografoAmatorialeDAO(),
                daoFactory.getFotografoProfessionistaDAO(),
                daoFactory.getUtenteRegistratoDAO()
        );
    }


    // getter del riferimento al SessionController
    public SessionController getSessionController() {
        return sessionController;
    }

    // getter del riferimento all'EmailBoundary
    public EmailBoundary getEmailBoundary() {return emailBoundary;}

    // getter del riferimento alla DAOFactory
    public DAOFactory getDAOFactory() {return daoFactory;}
}
