package dao;

import config.ConfigurationManager;
import config.ModalitaEsecuzione;
import dao.database.factory.DatabaseDAOFactory;
import dao.inmemory.factory.InMemoryDAOFactory;
import dao.interfacce.ConversazioneDAO;
import dao.interfacce.CredenzialiDAO;
import dao.interfacce.FotografiaDAO;
import dao.interfacce.FotografoAmatorialeDAO;
import dao.interfacce.FotografoProfessionistaDAO;
import dao.interfacce.MessaggioDAO;
import dao.interfacce.UtenteRegistratoDAO;
/* import dao.inmemory.factory.InMemoryDAOFactory; */

/** Classe con responsabilità di creazione delle classi DAO concrete, in funzione della proprietà MODALITA_ESECUZIONE.
 *  Applicazione pattern singleton: può esistere un'unica istanza di tale classe
 */
public abstract class DAOFactory {

    //riferimento all'unica istanza di DAOFactory esistente
    private static DAOFactory instance;


    // Costruttore DAOFactory: dichiarato esplicitamente protected
    // solo le sottoclassi possono invocarlo tramite direttiva super()
    protected DAOFactory() {}


    // Metodo che restituisce l'unico riferimento a DAOFactory se esiste, la crea altrimenti
    public static DAOFactory getInstance() {
        if (instance == null) {
            instance = creaFactory();
        }
        return instance;
    }

    // Metodo statico con responsabilità di creazione di un'istanza concreta di DAOFactory
    private static DAOFactory creaFactory() {

        // recupera il riferimento a ConfigurationManager
        ConfigurationManager configurationManager = ConfigurationManager.getInstance();

        // recupera il valore della proprietà MODALITA_ESECUZIONE
        ModalitaEsecuzione modalita = configurationManager.getModalitaEsecuzione();

        // crea una istanza concreta di DAOFactory, in funzione di MODALITA_ESECUZIONE
        return switch (modalita) {
            case DEMO -> new InMemoryDAOFactory();
            case FULL -> new DatabaseDAOFactory(configurationManager.getTipologiaPersistenzaFotografia());
        };
    }

    public abstract CredenzialiDAO getCredenzialiDAO();

    public abstract FotografoAmatorialeDAO getFotografoAmatorialeDAO();

    public abstract FotografoProfessionistaDAO getFotografoProfessionistaDAO();

    public abstract UtenteRegistratoDAO getUtenteRegistratoDAO();

    public abstract FotografiaDAO getFotografiaDAO();

    public abstract ConversazioneDAO getConversazioneDAO();

    public abstract MessaggioDAO getMessaggioDAO();
}
