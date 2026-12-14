package dao.database.factory;

import config.TipologiaPersistenzaFotografia;
import dao.*;
import dao.database.*;
import dao.filesystem.FileSystemFotografiaDAO;
import dao.interfacce.credenziali.CredenzialiDAO;
import dao.interfacce.credenziali.CredenzialiDAOPersistence;
import dao.interfacce.datiexiffotografia.DatiExifFotografiaDAOPersistence;
import dao.interfacce.fotografia.FotografiaDAO;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAOPersistence;

public class DatabaseDAOFactory extends DAOFactory {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;
    private final FotografiaDAO fotografiaDAO;

    private final CredenzialiDAOPersistence credenzialiDAOPersistence;
    private final UtenteRegistratoDAOPersistence utenteRegistratoDAOPersistence;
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

        this.fotografoAmatorialeDAO = new DatabaseFotografoAmatorialeDAO(credenzialiDAOPersistence, utenteRegistratoDAOPersistence);

        this.fotografoProfessionistaDAO = new DatabaseFotografoProfessionistaDAO(credenzialiDAOPersistence);

        this.datiExifFotografiaDAOPersistence = new DatabaseDatiExifFotografiaDAO();

        // Fotografia è l'unica entity ad avere DAO implementata sia in database che filesystem
        // l'implementazione adottata è stabilita dalla proprietà TipologiaPersistenzaFotografia
        this.fotografiaDAO = switch (tipoPersistenza) {
            case DATABASE -> new DatabaseFotografiaDAO(datiExifFotografiaDAOPersistence);
            case FILESYSTEM -> new FileSystemFotografiaDAO(/* stessi attributi */);
        };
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
