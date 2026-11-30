package Controller.session;

import bean.LoginBean;
import dao.CredenzialiDAO;
import dao.FotografoAmatorialeDAO;
import dao.FotografoProfessionistaDAO;
import exception.InvalidInputException;
import model.Credenziali;
import model.UtenteRegistrato;

import java.sql.SQLException;
import java.util.Objects;

public class LoginController {

    public UtenteRegistrato login(LoginBean loginBean) throws SQLException {

        //verifica esistenza riferimento valido a loginBean
        if (loginBean == null) {
            throw new InvalidInputException("Credenziali mancanti");
        }

        //estrai contenuto LoginBean
        String username = loginBean.getUsername();
        String password = loginBean.getPassword();

        //verifica correttezza sintattica contenuto LoginBean:
        //stringhe diverse da null, non vuote e di lunghezza <=20
        if (username == null || password == null ||
                username.isBlank() || password.isBlank() ||
                username.length() > 20 || password.length() > 20) {
            throw new InvalidInputException("Credenziali non valide");
        }

        //invoca DAO per verificare correttezza credenziali inserite
        CredenzialiDAO credenzialiDAO = new CredenzialiDAO();
        Credenziali credenziali = credenzialiDAO.findByUsername(username);
        if((credenziali == null) || (!Objects.equals(credenziali.getPassword(), password))) {
            throw new InvalidInputException("Credenziali non valide");
        }

        //recupera e restituisce info necessarie all'avvio della sessione dell'utente
        UtenteRegistrato profiloFotografo = switch (credenziali.getRuolo()) {
            case FOTOGRAFOAMATORIALE -> {
                //recupera info di FotografoAmatoriale che si è autenticato, in funzione delle credenziali inserite
                FotografoAmatorialeDAO fotografoAmatorialeDAO = new FotografoAmatorialeDAO();
                yield fotografoAmatorialeDAO.findByCredentials(credenziali);
            }
            case FOTOGRAFOPROFESSIONISTA -> {
                //recupera info di FotografoProfessionista che si è autenticato, in funzione delle credenziali inserite
                FotografoProfessionistaDAO fotografoProfessionistaDAO = new FotografoProfessionistaDAO();
                yield fotografoProfessionistaDAO.findByCredentials(credenziali);
            }
        };

        //gestione caso di inconsistenza nel db: le credenziali non possiedono un profilo associato
        if (profiloFotografo == null) {
            throw new IllegalStateException("Profilo non trovato");
        }

        //restituisce riferimento all'oggetto profilo del fotografo autenticato
        return profiloFotografo;
    }
}
