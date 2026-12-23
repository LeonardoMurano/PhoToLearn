package dao.database.factory;

import config.TipologiaPersistenzaFotografia;
import dao.*;
import dao.database.*;
import dao.filesystem.FileSystemFotografiaDAO;
import dao.interfacce.conversazione.ConversazioneDAO;
import dao.interfacce.credenziali.CredenzialiDAO;
import dao.interfacce.datiexiffotografia.DatiExifFotografiaDAOPersistence;
import dao.interfacce.fotografia.FotografiaDAO;
import dao.interfacce.fotografia.FotografiaDAOPersistence;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import dao.interfacce.messaggio.MessaggioDAO;
import dao.interfacce.messaggio.MessaggioDAOPersistence;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;

import static config.TipologiaPersistenzaFotografia.DATABASE;

public class DatabaseDAOFactory extends DAOFactory {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;
    private final FotografiaDAO fotografiaDAO;
    private final ConversazioneDAO conversazioneDAO;
    private final MessaggioDAO messaggioDAO;

    // Costruttore di DatabaseDAOFactory
    // public per consentire l'invocazione da parte di DAOFactory
    // per convenzione, la responsabilità di creator di DatabaseDAOFactory è assegnata unicamente a DAOFactory
    public DatabaseDAOFactory(TipologiaPersistenzaFotografia tipoPersistenza) {

        DatabaseCredenzialiDAO databaseCredenzialiDAO = new DatabaseCredenzialiDAO();
        this.credenzialiDAO = databaseCredenzialiDAO;

        this.utenteRegistratoDAO = new DatabaseUtenteRegistratoDAO();

        DatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence = new DatabaseDatiExifFotografiaDAO();

        // Fotografia è l'unica entity ad avere DAO implementata sia in database che filesystem
        // l'implementazione adottata è stabilita dalla proprietà TipologiaPersistenzaFotografia
        FotografiaDAOPersistence fotografiaDAOPersistence;
        if(tipoPersistenza == DATABASE){
            DatabaseFotografiaDAO databaseFotografiaDAO = new DatabaseFotografiaDAO(datiExifFotografiaDAOPersistence);
            this.fotografiaDAO = databaseFotografiaDAO;
            fotografiaDAOPersistence = databaseFotografiaDAO;
        } else {
            FileSystemFotografiaDAO fileSystemFotografiaDAO = new FileSystemFotografiaDAO(/* stessi attributi */);
            this.fotografiaDAO = fileSystemFotografiaDAO;
            fotografiaDAOPersistence = fileSystemFotografiaDAO;
        }

        DatabaseFotografoProfessionistaDAO databaseFotografoProfessionistaDAO =
                new DatabaseFotografoProfessionistaDAO(
                        databaseCredenzialiDAO,
                        fotografiaDAOPersistence
                );

        this.fotografoProfessionistaDAO = databaseFotografoProfessionistaDAO;

        DatabaseFotografoAmatorialeDAO databaseFotografoAmatorialeDAO =
                new DatabaseFotografoAmatorialeDAO(
                        databaseCredenzialiDAO,
                        databaseFotografoProfessionistaDAO
                );

        this.fotografoAmatorialeDAO = databaseFotografoAmatorialeDAO;

        DatabaseMessaggioDAO databaseMessaggioDAO = new DatabaseMessaggioDAO();
        this.messaggioDAO = databaseMessaggioDAO;

        this.conversazioneDAO = new DatabaseConversazioneDAO(
                databaseMessaggioDAO,
                databaseFotografoAmatorialeDAO,
                databaseFotografoProfessionistaDAO
        );
    }

    // Getter delle DAO
    @Override
    public CredenzialiDAO getCredenzialiDAO() {return credenzialiDAO;}

    @Override
    public FotografoAmatorialeDAO getFotografoAmatorialeDAO() {return fotografoAmatorialeDAO;}

    @Override
    public FotografoProfessionistaDAO getFotografoProfessionistaDAO() {return fotografoProfessionistaDAO;}

    @Override
    public UtenteRegistratoDAO getUtenteRegistratoDAO() {return utenteRegistratoDAO;}

    @Override
    public FotografiaDAO getFotografiaDAO() {return fotografiaDAO;}

    @Override
    public ConversazioneDAO getConversazioneDAO() {return conversazioneDAO;}

    @Override
    public MessaggioDAO getMessaggioDAO() {return messaggioDAO;}
}
