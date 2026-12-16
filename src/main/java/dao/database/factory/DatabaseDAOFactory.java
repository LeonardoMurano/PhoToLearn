package dao.database.factory;

import config.TipologiaPersistenzaFotografia;
import dao.*;
import dao.database.*;
import dao.filesystem.FileSystemFotografiaDAO;
import dao.interfacce.credenziali.CredenzialiDAO;
import dao.interfacce.credenziali.CredenzialiDAOPersistence;
import dao.interfacce.datiexiffotografia.DatiExifFotografiaDAOPersistence;
import dao.interfacce.fotografia.FotografiaDAO;
import dao.interfacce.fotografia.FotografiaDAOPersistence;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAOPersistence;

import static config.TipologiaPersistenzaFotografia.DATABASE;
import static config.TipologiaPersistenzaFotografia.FILESYSTEM;

public class DatabaseDAOFactory extends DAOFactory {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;
    private final FotografiaDAO fotografiaDAO;

    private final CredenzialiDAOPersistence credenzialiDAOPersistence;
    private final UtenteRegistratoDAOPersistence utenteRegistratoDAOPersistence;
    private final FotografiaDAOPersistence fotografiaDAOPersistence;
    private final DatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence;

    // Costruttore di DatabaseDAOFactory
    // public per consentire l'invocazione da parte di DAOFactory
    // per convenzione, la responsabilità di creator di DatabaseDAOFactory è assegnata unicamente a DAOFactory
    public DatabaseDAOFactory(TipologiaPersistenzaFotografia tipoPersistenza) {

        DatabaseCredenzialiDAO databaseCredenzialiDAO = new DatabaseCredenzialiDAO();
        this.credenzialiDAO = databaseCredenzialiDAO;
        this.credenzialiDAOPersistence = databaseCredenzialiDAO;

        DatabaseUtenteRegistratoDAO databaseUtenteRegistratoDAO = new DatabaseUtenteRegistratoDAO();
        this.utenteRegistratoDAO = databaseUtenteRegistratoDAO;
        this.utenteRegistratoDAOPersistence = databaseUtenteRegistratoDAO;

        this.datiExifFotografiaDAOPersistence = new DatabaseDatiExifFotografiaDAO();

        // Fotografia è l'unica entity ad avere DAO implementata sia in database che filesystem
        // l'implementazione adottata è stabilita dalla proprietà TipologiaPersistenzaFotografia
        if(tipoPersistenza == DATABASE){
            DatabaseFotografiaDAO databaseFotografiaDAO = new DatabaseFotografiaDAO(datiExifFotografiaDAOPersistence);
            this.fotografiaDAO = databaseFotografiaDAO;
            this.fotografiaDAOPersistence = databaseFotografiaDAO;
        } else {
            FileSystemFotografiaDAO fileSystemFotografiaDAO = new FileSystemFotografiaDAO(/* stessi attributi */);
            this.fotografiaDAO = fileSystemFotografiaDAO;
            this.fotografiaDAOPersistence = fileSystemFotografiaDAO;
        };

        this.fotografoAmatorialeDAO = new DatabaseFotografoAmatorialeDAO(
                credenzialiDAOPersistence,
                utenteRegistratoDAOPersistence);

        this.fotografoProfessionistaDAO = new DatabaseFotografoProfessionistaDAO(
                credenzialiDAOPersistence,
                fotografiaDAOPersistence);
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
}
