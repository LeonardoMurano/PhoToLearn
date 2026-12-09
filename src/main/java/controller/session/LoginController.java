package controller.session;

import bean.LoginBean;
import dao.interfacce.credenziali.CredenzialiDAO;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import exception.InvalidInputException;
import model.Credenziali;
import model.UtenteRegistrato;

import java.util.Objects;

public class LoginController {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;

    // Costruttore LoginController
    public LoginController(
            CredenzialiDAO credenzialiDAO,
            FotografoAmatorialeDAO fotografoAmatorialeDAO,
            FotografoProfessionistaDAO fotografoProfessionistaDAO) {

        this.credenzialiDAO = credenzialiDAO;
        this.fotografoAmatorialeDAO = fotografoAmatorialeDAO;
        this.fotografoProfessionistaDAO = fotografoProfessionistaDAO;
    }


    public UtenteRegistrato login(LoginBean loginBean) {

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
        Credenziali credenziali = credenzialiDAO.findByUsername(username);
        if((credenziali == null) || (!Objects.equals(credenziali.getPassword(), password))) {
            throw new InvalidInputException("Credenziali non valide");
        }

        //recupera e restituisce info necessarie all'avvio della sessione dell'utente
        UtenteRegistrato profiloFotografo = switch (credenziali.getRuolo()) {
            case FOTOGRAFOAMATORIALE ->{
                //recupera info di FotografoAmatoriale che si è autenticato, in funzione delle credenziali inserite
                    yield fotografoAmatorialeDAO.findByCredentials(credenziali);
            }
            case FOTOGRAFOPROFESSIONISTA -> {
                //recupera info di FotografoProfessionista che si è autenticato, in funzione delle credenziali inserite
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
