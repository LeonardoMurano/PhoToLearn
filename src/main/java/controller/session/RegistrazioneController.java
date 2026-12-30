package controller.session;

import bean.mailservice.EmailBean;
import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import bean.presentazione.RegistrazioneBean;
import bean.presentazione.TipologiaProfiloBean;
import bean.presentazione.TokenBean;
import boundary.EmailBoundary;
import dao.interfacce.CredenzialiDAO;
import dao.interfacce.FotografoAmatorialeDAO;
import dao.interfacce.FotografoProfessionistaDAO;
import dao.interfacce.UtenteRegistratoDAO;
import exception.EmailSendingException;
import exception.InvalidInputException;
import jakartamailservice.factory.EmailFactory;
import model.*;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;


public class RegistrazioneController {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();       /* riferimento all'oggetto responsabile della creazione del token */
    private final EmailBoundary emailBoundary;                                  /* riferimento alla boundary verso il servizio di posta elettronica */
    private String tokenGenerato;                                               /* riferimento alla stringa che rappresenta il token generato */
    private Instant scadenzaToken;                                              /* riferimento alla stringa che rappresenta l'orario di scadenza del token */
    private static final Duration DURATA_TOKEN = Duration.ofMinutes(5);         /* riferimento oggetto che rappresenta una durata di 5 minuti */
    private UtenteRegistrato nuovoProfilo;                                      /* riferimento oggetto rappresentante il profilo del nuovo utente registrato */

    // riferimenti a classi DAO utilizzate in RegistrazioneController
    private final CredenzialiDAO  credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final UtenteRegistratoDAO utenteRegistratoDAO;


    // Costruttore RegistrazioneController
    public RegistrazioneController(
            EmailBoundary emailBoundary,
            CredenzialiDAO credenzialiDAO,
            FotografoAmatorialeDAO fotografoAmatorialeDAO,
            FotografoProfessionistaDAO fotografoProfessionistaDAO,
            UtenteRegistratoDAO utenteRegistratoDAO
    ) {
        this.emailBoundary = emailBoundary;
        this.credenzialiDAO = credenzialiDAO;
        this.fotografoAmatorialeDAO = fotografoAmatorialeDAO;
        this.fotografoProfessionistaDAO = fotografoProfessionistaDAO;
        this.utenteRegistratoDAO = utenteRegistratoDAO;
    }


    public void iniziaRegistrazione(RegistrazioneBean registrazioneBean) {

        //verifica esistenza riferimento valido a RegistrazioneBean
        if (registrazioneBean == null) {
            throw new InvalidInputException("Dati dell'utente mancanti");
        }

        //estrazione contenuto RegistrazioneBean
        Ruolo ruolo = mappaTipologiaInRuolo(registrazioneBean.getTipologia());
        String username = registrazioneBean.getUsername();
        String password = registrazioneBean.getPassword();
        String nome = registrazioneBean.getNome();
        String cognome = registrazioneBean.getCognome();
        String email = registrazioneBean.getEmail();
        LocalDate dataNascita = registrazioneBean.getDataNascita();


        //costruisce oggetto Credenziali
        Credenziali nuoveCredenziali = new Credenziali(username, password, ruolo);

        //costruisce oggetto FotografoProfessionista o FotografoAmatoriale, in base al ruolo scelto
        //alla creazione, vengono eseguiti controlli di sintassi sugli attributi del loro stato
        switch (ruolo) {
            case FOTOGRAFOAMATORIALE ->
                nuovoProfilo = new FotografoAmatoriale(
                        nome,
                        cognome,
                        email,
                        dataNascita,
                        nuoveCredenziali);

            case FOTOGRAFOPROFESSIONISTA ->{
                InizializzazioneProfiloProfessionistaBean specificheDefault = new InizializzazioneProfiloProfessionistaBean(
                        null,
                        null,
                        new ArrayList<>()
                );
                nuovoProfilo = new FotografoProfessionista(
                        nome,
                        cognome,
                        email,
                        dataNascita,
                        nuoveCredenziali,
                        specificheDefault);
            }

            default ->
                throw new IllegalStateException("ruolo non valido");
            }


        //verifica la disponibilità di username ed email scelti
        verificaDisponibilitaDati(username, email);

        //genera token pseudocasuale
        tokenGenerato = generaTokenVerificaEmail();

        //costruisci e invia nuova email contenente il token pseudocasuale generato
        inviaEmailVerifica(nuovoProfilo, tokenGenerato);

        //imposta l'orario al quale il token scade
        scadenzaToken = Instant.now().plus(DURATA_TOKEN);
    }


    private void verificaDisponibilitaDati(String username, String email) {

        //verifica disponibilità username
        if (credenzialiDAO.existsByUsername(username)) {
            throw new InvalidInputException("Username non disponibile");
        }

        //verifica disponibilità email
        if (utenteRegistratoDAO.existsByEmail(email)) {
            throw new InvalidInputException("Esiste già un account con questa email");
        }
    }

    private String generaTokenVerificaEmail() {

        //genera token compreso nell'intervallo [0; 1000000)
        int token = SECURE_RANDOM.nextInt(1_000_000);

        //esegue left-padding sul token, fino a raggiungere una lunghezza di 6 caratteri
        return String.format("%06d", token);
    }


    private void inviaEmailVerifica(UtenteRegistrato nuovoProfilo, String token) {

        EmailBean email = EmailFactory.getInstance().creaEmailVerifica(nuovoProfilo.getEmail(), token);

        emailBoundary.trasmettiEmail(email);
    }


    public UtenteRegistrato concludiRegistrazione(TokenBean tokenBean) {

        // Verifica che esista una registrazione in corso
        if (nuovoProfilo == null || tokenGenerato == null || scadenzaToken == null) {
            throw new IllegalStateException("Nessuna registrazione in corso");
        }

        // Verifica esistenza riferimento valido a TokenBean
        if (tokenBean == null) {
            throw new InvalidInputException("Token mancante");
        }

        // Convalida del token inserito
        convalidaToken(tokenBean.getToken());

        // Serializzazione del profilo del nuovo utente registrato
        serializzaProfilo(nuovoProfilo);

        try {
            // Costruisci e invia email di conferma registrazione completata con successo
            inviaEmailConfermaRegistrazione(nuovoProfilo);
        } catch (EmailSendingException _) {
            // la registrazione è comunque conclusa con successo: l'eccezione viene ignorata
        }

        // Restituisce riferimento al profilo del nuovo utente registrato al sistema
        return nuovoProfilo;
    }


    private void convalidaToken(String tokenInserito) {

        // Esegui controlli sintattici sul contenuto di tokenInserito
        if (tokenInserito == null || tokenInserito.isBlank()) {
            throw new InvalidInputException("Token mancante");
        }

        // Verifica che il token non sia scaduto
        if (!Instant.now().isBefore(scadenzaToken)) {
            throw new InvalidInputException("Il codice di verifica è scaduto");
        }

        // Verifica la corrispondenza tra tokenInserito e tokenGenerato
        if (!tokenGenerato.equals(tokenInserito)) {
            throw new InvalidInputException("Il codice di verifica inserito è errato");
        }
    }


    private void serializzaProfilo(UtenteRegistrato profilo) {

        switch (profilo) {

            // serializzazione del nuovo profilo di FotografoAmatoriale
            case FotografoAmatoriale fotografoAmatoriale -> fotografoAmatorialeDAO.registra(fotografoAmatoriale);

            // serializzazione del nuovo profilo di FotografoProfessionista
            case FotografoProfessionista fotografoProfessionista -> fotografoProfessionistaDAO.registra(fotografoProfessionista);

            default -> throw new IllegalStateException("Tipologia di profilo non supportata");

        }
    }

    private void inviaEmailConfermaRegistrazione(UtenteRegistrato nuovoProfilo) {

        EmailBean email = EmailFactory.getInstance().creaEmailConfermaRegistrazione(nuovoProfilo.getEmail());

        emailBoundary.trasmettiEmail(email);
    }


    private Ruolo mappaTipologiaInRuolo(TipologiaProfiloBean.Tipologia tipologia) {

        return switch (tipologia) {
            case FOTOGRAFO_AMATORIALE -> Ruolo.FOTOGRAFOAMATORIALE;
            case FOTOGRAFO_PROFESSIONISTA -> Ruolo.FOTOGRAFOPROFESSIONISTA;
            case null -> throw new InvalidInputException("Tipologia di profilo mancante");
        };
    }
}