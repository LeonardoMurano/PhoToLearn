package dao.database.factory;

import config.TipologiaPersistenzaFotografia;
import dao.*;
import dao.database.*;
import dao.filesystem.FileSystemFotografiaDAO;

public class DatabaseDAOFactory extends DAOFactory {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;
    private final FotografiaDAO fotografiaDAO;

    // Costruttore di DatabaseDAOFactory
    // public per consentire l'invocazione da parte di DAOFactory
    // per convenzione, la responsabilità di creator di DatabaseDAOFactory è assegnata unicamente a DAOFactory
    public DatabaseDAOFactory(TipologiaPersistenzaFotografia tipoPersistenza) {

        this.credenzialiDAO = new DatabaseCredenzialiDAO();
        this.fotografoAmatorialeDAO = new DatabaseFotografoAmatorialeDAO();
        this.fotografoProfessionistaDAO = new DatabaseFotografoProfessionistaDAO();
        this.utenteRegistratoDAO = new DatabaseUtenteRegistratoDAO();

        // Fotografia è l'unica entity ad avere DAO implementata sia in database che filesystem
        // l'implementazione adottata è stabilita dalla proprietà TipologiaPersistenzaFotografia
        this.fotografiaDAO = switch (tipoPersistenza) {
            case DATABASE -> new DatabaseFotografiaDAO();
            case FILESYSTEM -> new FileSystemFotografiaDAO();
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
