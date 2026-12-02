package Controller.session;

import bean.RegistrazioneBean;
import dao.CredenzialiDAO;
import dao.UtenteRegistratoDAO;
import exception.InvalidInputException;
import model.Credenziali;
import model.FotografoAmatoriale;
import model.Ruolo;
import model.UtenteRegistrato;

import java.sql.SQLException;
import java.time.LocalDate;

public class RegistrazioneController {

    private RegistrazioneBean registrazioneBean;
    private String tokenGenerato;


    public UtenteRegistrato registrazione(RegistrazioneBean registrazioneBean) {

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

        //costruisce oggetto Credenziali
        Credenziali credenziali = new Credenziali(username, password, ruolo);
        //costruisce oggetto FotografoProfessionista o FotografoAmatoriale, in base al ruolo scelto
        switch (credenziali.getRuolo()){
            case FOTOGRAFOAMATORIALE -> FotografoAmatoriale nuovoProfilo = new FotografoAmatoriale(
                    nome,
                    cognome,
                    email,
                    //... CREA COSTRUTTORE CHE CREA AL PROPRIO INTERNO OGGETTO DI Credenziali
            )
        }

        //verifica la disponibilità di username ed email scelti
        verificaDisponibilitaDati(username, email);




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





}