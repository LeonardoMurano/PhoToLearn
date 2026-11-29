package Controller.session;

import bean.LoginBean;
import dao.CredenzialiDAO;
import exception.InvalidInputException;
import model.Credenziali;
import model.Ruolo;

import java.sql.SQLException;
import java.util.Objects;

public class LoginController {

    public void start(LoginBean loginBean) throws SQLException {
        //estrai contenuto LoginBean
        String username = loginBean.getUsername();
        String password = loginBean.getPassword();

        //verifica correttezza sintattica contenuto LoginBean
        if((username.length() > 20) || (password.length() > 20)) {
            throw new InvalidInputException("Credenziali non valide");
        }

        //invoca DAO per verificare correttezza credenziali inserite
        CredenzialiDAO credenzialiDAO = new CredenzialiDAO();
        Credenziali credenziali = credenzialiDAO.findByUsername(username);
        if((credenziali == null) || (!Objects.equals(credenziali.getPassword(), password))) {
            throw new InvalidInputException("Credenziali non valide");
        }

        //recupera info necessarie all'avvio della sessione dell'utente
        switch(credenziali.getRuolo()) {

            case FOTOGRAFOAMATORIALE: {
                //DAO recupero profilo fotAma
                break;
            }

            case FOTOGRAFOPROFESSIONISTA: {
                //DAO recupero profilo fotPro
                break;
            }
        }
    }

}
