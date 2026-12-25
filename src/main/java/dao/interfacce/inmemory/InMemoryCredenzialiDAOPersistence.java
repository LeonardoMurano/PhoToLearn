package dao.interfacce.inmemory;

import model.Credenziali;

public interface InMemoryCredenzialiDAOPersistence {

    void registra(Credenziali credenziali);

    void aggiornaPassword(Credenziali credenziali);

    Credenziali findArchiviatoByUsername(String username);

    Credenziali findByUsername(String username);
}
