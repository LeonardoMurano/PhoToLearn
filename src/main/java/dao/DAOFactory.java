package dao;

import config.ConfigurationManager;
import config.ModalitaEsecuzione;
import dao.database.factory.DatabaseDAOFactory;
import dao.interfacce.conversazione.ConversazioneDAO;
import dao.interfacce.credenziali.CredenzialiDAO;
import dao.interfacce.fotografia.FotografiaDAO;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import dao.interfacce.messaggio.MessaggioDAO;
import dao.interfacce.utenteregistrato.UtenteRegistratoDAO;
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
            /* DEMO STUB - da sostituire con: new InMemoryDAOFactory */
            case DEMO -> new DatabaseDAOFactory(configurationManager.getTipologiaPersistenzaFotografia());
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
