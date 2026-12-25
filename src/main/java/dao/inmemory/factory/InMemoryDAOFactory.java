package dao.inmemory.factory;

import dao.DAOFactory;
import dao.inmemory.*;
import dao.interfacce.ConversazioneDAO;
import dao.interfacce.CredenzialiDAO;
import dao.interfacce.FotografiaDAO;
import dao.interfacce.FotografoAmatorialeDAO;
import dao.interfacce.FotografoProfessionistaDAO;
import dao.interfacce.MessaggioDAO;
import dao.interfacce.UtenteRegistratoDAO;
import dao.interfacce.inmemory.InMemoryDatiExifFotografiaDAOPersistence;

public class InMemoryDAOFactory extends DAOFactory {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;
    private final FotografiaDAO fotografiaDAO;
    private final ConversazioneDAO conversazioneDAO;
    private final MessaggioDAO messaggioDAO;

    // Costruttore di InMemoryDAOFactory
    // public per consentire l'invocazione da parte di DAOFactory
    // per convenzione, la responsabilità di creazione di InMemoryDAOFactory è assegnata unicamente a DAOFactory
    public InMemoryDAOFactory() {

        InMemoryCredenzialiDAO inMemoryCredenzialiDAO = new InMemoryCredenzialiDAO();
        this.credenzialiDAO = inMemoryCredenzialiDAO;

        InMemoryDatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence = new InMemoryDatiExifFotografiaDAO();

        InMemoryFotografiaDAO inMemoryFotografiaDAO = new InMemoryFotografiaDAO(datiExifFotografiaDAOPersistence);
        this.fotografiaDAO = inMemoryFotografiaDAO;

        InMemoryFotografoProfessionistaDAO inMemoryFotografoProfessionistaDAO =
                new InMemoryFotografoProfessionistaDAO(
                        inMemoryCredenzialiDAO,
                        inMemoryFotografiaDAO
                );
        this.fotografoProfessionistaDAO = inMemoryFotografoProfessionistaDAO;

        InMemoryFotografoAmatorialeDAO inMemoryFotografoAmatorialeDAO =
                new InMemoryFotografoAmatorialeDAO(
                        inMemoryCredenzialiDAO,
                        inMemoryFotografoProfessionistaDAO
                );
        this.fotografoAmatorialeDAO = inMemoryFotografoAmatorialeDAO;

        this.utenteRegistratoDAO = new InMemoryUtenteRegistratoDAO(
                inMemoryFotografoAmatorialeDAO,
                inMemoryFotografoProfessionistaDAO
        );

        InMemoryMessaggioDAO inMemoryMessaggioDAO = new InMemoryMessaggioDAO(
                inMemoryFotografoAmatorialeDAO,
                inMemoryFotografoProfessionistaDAO
        );
        this.messaggioDAO = inMemoryMessaggioDAO;

        this.conversazioneDAO = new InMemoryConversazioneDAO(
                inMemoryMessaggioDAO,
                inMemoryFotografoAmatorialeDAO,
                inMemoryFotografoProfessionistaDAO
        );

        // Dopo aver istanziato le InMemory...DAO, inizializza i dati di testing
        new DataInitializer(
                credenzialiDAO,
                fotografoAmatorialeDAO,
                fotografoProfessionistaDAO,
                conversazioneDAO,
                messaggioDAO
        ).initialize();
    }


    // Getter delle DAO

    @Override
    public CredenzialiDAO getCredenzialiDAO() {
        return credenzialiDAO;
    }

    @Override
    public FotografoAmatorialeDAO getFotografoAmatorialeDAO() {
        return fotografoAmatorialeDAO;
    }

    @Override
    public FotografoProfessionistaDAO getFotografoProfessionistaDAO() {
        return fotografoProfessionistaDAO;
    }

    @Override
    public UtenteRegistratoDAO getUtenteRegistratoDAO() {
        return utenteRegistratoDAO;
    }

    @Override
    public FotografiaDAO getFotografiaDAO() {
        return fotografiaDAO;
    }

    @Override
    public ConversazioneDAO getConversazioneDAO() {
        return conversazioneDAO;
    }

    @Override
    public MessaggioDAO getMessaggioDAO() {
        return messaggioDAO;
    }
}

