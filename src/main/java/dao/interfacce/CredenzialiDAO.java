package dao.interfacce;

import model.Credenziali;

public interface CredenzialiDAO {

    //operazione che restituisce un oggetto Credenziali, dato un nomeUtente
    Credenziali findByUsername(String nomeUtente);

    //operazione che verifica l'esistenza di un'entity serializzata con un determinato username
    boolean existsByUsername(String username);
}
