package context;

import boundary.EmailBoundary;
import boundary.ExifBoundary;
import boundary.FileSystemBoundary;
import controller.session.SessionController;
import dao.DAOFactory;
import exiftoolsservice.ExifToolsBoundary;
import filesystemservice.JavaIOFileSystemBoundary;
import imageoptimizationservice.ImageOptimizationService;
import jakartamailservice.JakartaMailEmailBoundary;

/** Classe con responsabilità di rappresentazione delle componenti condivise del sistema.
 *  Le componenti rappresentate da ApplicationContext hanno ciclo di vita uguale all'esecuzione dell'applicazione.
 *  Applicazione GoF singleton: impedisce strutturalmente la creazione di più oggetti di ApplicationContext
 */
public class ApplicationContext {

    // Riferimento all'unica istanza di ApplicationContext
    private static ApplicationContext instance;

    // Riferimento al controller responsabile della gestione della sessione utente
    private final SessionController sessionController;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio di posta elettronica
    private final EmailBoundary emailBoundary;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il filesystem
    private final FileSystemBoundary fileSystemBoundary;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio di estrazione metadati Exif
    private final ExifBoundary exifBoundary;
    // Riferimento al modulo responsabile dell'ottimizzazione delle immagini
    private final ImageOptimizationService imageOptimizationService;
    // Riferimento componente responsabile della creazione delle istanze concrete di classi DAO
    private final DAOFactory daoFactory;


    // Costruttore ApplicationContext
    private ApplicationContext() {

        // Crea l'istanza concreta di boundary per la gestione delle interazioni con il servizio di posta elettronica
        this.emailBoundary = new JakartaMailEmailBoundary();
        // Crea l'istanza concreta di boundary per la gestione delle interazioni con il filesystem
        this.fileSystemBoundary = new JavaIOFileSystemBoundary();
        // Crea l'istanza concreta di boundary per la gestione delle interazioni con il servizio di estrazione metadati Exif
        this.exifBoundary = new ExifToolsBoundary();
        // Crea l'istanza di ImageOptimizationService
        this.imageOptimizationService = new ImageOptimizationService();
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


    // Metodo che restituisce l'unico riferimento ad ApplicationContext se esiste, la crea altrimenti
    public static ApplicationContext getInstance() {
        if(instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }


    // getter del riferimento al SessionController
    public SessionController getSessionController() {
        return sessionController;
    }

    // getter del riferimento all'EmailBoundary
    public EmailBoundary getEmailBoundary() {return emailBoundary;}

    // getter del riferimento al FileSystemBoundary
    public FileSystemBoundary getFileSystemBoundary() {return fileSystemBoundary;}

    // getter del riferimento al ExifBoundary
    public ExifBoundary getExifBoundary() {return exifBoundary;}

    // getter del riferimento a ImageOptimizationService
    public ImageOptimizationService getImageOptimizationService() {
        return imageOptimizationService;
    }

    // getter del riferimento alla DAOFactory
    public DAOFactory getDAOFactory() {return daoFactory;}
}
