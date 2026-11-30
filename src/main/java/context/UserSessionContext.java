package context;

import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Ruolo;
import model.UtenteRegistrato;

import java.util.Objects;

//classe con responsabilità di rappresentazione del contesto della sessione utente;
//ha ciclo di vita con inizio al login e termine al logout
public class UserSessionContext {

    //riferimento al profilo dell'utente autenticato
    private final UtenteRegistrato profiloUtente;

    //flag che indica se la sessione è attiva
    private boolean active;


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


    //verifica se la sessione è attiva
    public boolean isActive() {
        return active;
    }


    //termina la sessione utente
    public void terminate() {
        active = false;
    }
}
