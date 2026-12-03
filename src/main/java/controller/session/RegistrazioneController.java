package controller.session;

import bean.RegistrazioneBean;
import controller.servizioPostaElettronica.InvioEmailController;
import dao.CredenzialiDAO;
import dao.UtenteRegistratoDAO;
import exception.InvalidInputException;
import jakartamailservice.factory.EmailFactory;
import model.*;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDate;


public class RegistrazioneController {

    private static final SecureRandom secureRandom = new SecureRandom();    /* riferimento all'oggetto responsabile della creazione del token */


    public UtenteRegistrato registrazione(RegistrazioneBean registrazioneBean) throws  SQLException {

        //verifica esistenza riferimento valido a RegistrazioneBean
        if (registrazioneBean == null) {
            throw new InvalidInputException("Dati dell'utente mancanti");
        }

        //estrazione contenuto RegistrazioneBean
        Ruolo ruolo = registrazioneBean.getRuolo();
        String username = registrazioneBean.getUsername();
        String password = registrazioneBean.getPassword();
        String nome = registrazioneBean.getNome();
        String cognome = registrazioneBean.getCognome();
        String email = registrazioneBean.getEmail();
        LocalDate dataNascita = registrazioneBean.getDataNascita();


        //costruisce oggetto FotografoProfessionista o FotografoAmatoriale, in base al ruolo scelto
        //alla creazione, vengono eseguiti controlli di sintassi sugli attributi del loro stato
        UtenteRegistrato nuovoProfilo;
        switch (ruolo) {
            case FOTOGRAFOAMATORIALE -> {
                nuovoProfilo = new FotografoAmatoriale(
                        nome,
                        cognome,
                        email,
                        dataNascita,
                        username,
                        password,
                        ruolo);
            }
            case FOTOGRAFOPROFESSIONISTA -> {
                nuovoProfilo = new FotografoProfessionista(
                        nome,
                        cognome,
                        email,
                        dataNascita,
                        username,
                        password,
                        ruolo);
            }
            default -> {
                throw new IllegalStateException("ruolo non valido");
            }
        }

        //verifica la disponibilità di username ed email scelti
        verificaDisponibilitaDati(username, email);

        //costruisci nuova email contenente il token pseudocasuale generato
        inviaEmailVerifica(nuovoProfilo, generaTokenVerificaEmail());


        return null;
    }


    private void verificaDisponibilitaDati(String username, String email) throws SQLException {

        //verifica disponibilità username
        CredenzialiDAO credenzialiDAO = new CredenzialiDAO();
        if (credenzialiDAO.existsByUsername(username)) {
            throw new InvalidInputException("Username non disponibile");
        }

        //verifica disponibilità email
        UtenteRegistratoDAO utenteRegistratoDAO = new UtenteRegistratoDAO();
        if (utenteRegistratoDAO.existsByEmail(email)) {
            throw new InvalidInputException("Esiste già un account con questa email");
        }
    }

    private String generaTokenVerificaEmail() {

        //genera token compreso nell'intervallo [0; 1000000)
        int token = secureRandom.nextInt(1_000_000);

        //esegue left-padding sul token, fino a raggiungere una lunghezza di 6 caratteri
        return String.format("%06d", token);
    }


    private void inviaEmailVerifica(UtenteRegistrato nuovoProfilo, String token) {

        Email email = EmailFactory.getInstance().creaEmailVerifica(nuovoProfilo.getEmail(), token);

        InvioEmailController invioEmailController = new InvioEmailController();
        invioEmailController.trasmettiEmail(email);
    }


}