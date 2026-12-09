package dao.interfacce.credenziali;

import model.Credenziali;

public interface CredenzialiDAO {

    //operazione che restituisce un oggetto Credenziali, dato un nomeUtente
    public Credenziali findByUsername(String nomeUtente);

    //operazione che verifica l'esistenza di un'entity serializzata con un determinato username
    public boolean existsByUsername(String username);
}
