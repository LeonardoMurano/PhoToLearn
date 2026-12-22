package context;

import bean.presentazione.TipologiaProfiloBean;
import controller.gestioneprofilo.GestioneFotografieProfiloController;
import controller.gestioneprofilo.GestioneProfiloController;
import controller.studiofotografia.GestioneNotificheController;
import controller.studiofotografia.RichiestaSpiegazioneController;
import controller.studiofotografia.StudioFotografiaController;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Ruolo;
import model.UtenteRegistrato;

import java.util.Objects;

//classe con responsabilità di rappresentazione del contesto della sessione utente;
//ha ciclo di vita con inizio al login e termine al logout
public class UserSessionContext {

    //riferimento al profilo dell'utente autenticato
    private UtenteRegistrato profiloUtente;

    //flag che indica se la sessione è attiva
    private boolean active;

    //riferimento all'ApplicationContext
    ApplicationContext applicationContext;

    //costruttore di UserSessionContext
    public UserSessionContext(UtenteRegistrato profiloUtente) {
        //Objects.requireNonNull(.) verifica che il riferimento all'oggetto sia !=null
        //necessario per impedire strutturalmente la creazione di una sessione utente senza un profilo associato
        this.profiloUtente = Objects.requireNonNull(profiloUtente);
        this.active = true;
    }


    //restituisce il profilo dell'utente autenticato
    public UtenteRegistrato getProfiloUtente() {

        if (!isActive()) {
            throw new IllegalStateException("Sessione terminata");
        }

        return profiloUtente;
    }

    public void setProfiloUtente(UtenteRegistrato profiloUtente) {

        if (!isActive()) {
            throw new IllegalStateException("Sessione terminata");
        }

        this.profiloUtente = Objects.requireNonNull(profiloUtente);
    }

    //restituisce il ruolo dell'utente autenticato
    public Ruolo getUserRole() {

        //recupera il tipo di istanza associata alla variabile UtenteRegistrato a runtime,
        // e in base a esso determina il ruolo dell'utente
        UtenteRegistrato profilo = getProfiloUtente();

        if (profilo instanceof FotografoAmatoriale) {
            return Ruolo.FOTOGRAFOAMATORIALE;
        } else if (profilo instanceof FotografoProfessionista) {
            return Ruolo.FOTOGRAFOPROFESSIONISTA;
        } else {
            throw new IllegalStateException("Tipo di utente non riconosciuto");
        }
    }


    // Restituisce il ruolo dell'utente autenticato incapsulato all'interno di un apposito bean
    public TipologiaProfiloBean getUserRoleBean() {

        //assegna a una variabile di tipo TipologiaProfiloBean.Tipologia
        // un valore in funzione del valore restituito da getUserRole()
        TipologiaProfiloBean.Tipologia tipologia = switch (getUserRole()) {
            case FOTOGRAFOAMATORIALE ->
                    TipologiaProfiloBean.Tipologia.FOTOGRAFO_AMATORIALE;

            case FOTOGRAFOPROFESSIONISTA ->
                    TipologiaProfiloBean.Tipologia.FOTOGRAFO_PROFESSIONISTA;
        };

        // costruisce e restituisce un nuovo oggetto di TipologiaProfiloBean
        return new TipologiaProfiloBean(tipologia);
    }


    //verifica se la sessione è attiva
    public boolean isActive() {
        return active;
    }


    //termina la sessione utente
    public void terminate() {
        active = false;
    }


    /** Metodi per la creazione di controller applicativi:
     *  - possiedono ciclo di vita pari a quello dello UC che coordinano;
     *  - quali controller è possibile utilizzare dipende dalla tipologia dell'utente autenticato;
     */

    public GestioneProfiloController createGestioneProfiloController() {
        return new GestioneProfiloController(this);
    }

    public GestioneFotografieProfiloController createGestioneFotografieProfiloController() {
        return new GestioneFotografieProfiloController(this);
    }

    public StudioFotografiaController createStudioFotografiaController() {
        return new StudioFotografiaController(this);
    }

    public GestioneNotificheController createGestioneNotificheController(
            FotografoProfessionista  fotografoProfessionista
    ) {
        return new GestioneNotificheController(this, fotografoProfessionista);
    }

    public RichiestaSpiegazioneController createRichiestaSpiegazioneController() {
        return new RichiestaSpiegazioneController(this);
    }
}
