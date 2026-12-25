package dao.inmemory;

import dao.interfacce.CredenzialiDAO;
import dao.interfacce.inmemory.InMemoryCredenzialiDAOPersistence;
import model.Credenziali;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class InMemoryCredenzialiDAO implements
        CredenzialiDAO,
        InMemoryCredenzialiDAOPersistence {

    // Archivio delle credenziali, indicizzate tramite username.
    private final Map<String, Credenziali> archivioCredenziali = new LinkedHashMap<>();


    @Override
    public Credenziali findByUsername(String username) {

        Objects.requireNonNull(username);

        // 1 - Recupera le credenziali dall'archivio.
        Credenziali credenzialiArchiviate =
                archivioCredenziali.get(username);

        if (credenzialiArchiviate == null) {
            return null;
        }

        // 2 - Restituisce una copia di lavoro
        return creaCopiaLavoro(credenzialiArchiviate);
    }


    @Override
    public boolean existsByUsername(String username) {

        Objects.requireNonNull(username);

        return archivioCredenziali.containsKey(username);
    }


    @Override
    public void registra(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        if (credenziali.isPasswordHidden()) {
            throw new IllegalArgumentException(
                    "Le credenziali utilizzate possiedono PASSWORD_HIDDEN."
            );
        }

        String username = credenziali.getUsername();

        if (archivioCredenziali.containsKey(username)) {
            throw new IllegalArgumentException(
                    "Esistono già credenziali associate a questo username."
            );
        }

        // Crea una nuova istanza da archiviare, distinta da quella ricevuta
        Credenziali credenzialiArchiviate =
                creaCopiaLavoro(credenziali);

        // Inserisce la copia creata nell'archivio
        archivioCredenziali.put(
                username,
                credenzialiArchiviate
        );
    }


    @Override
    public void aggiornaPassword(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        if (credenziali.isPasswordHidden()) {
            throw new IllegalArgumentException(
                    "Le credenziali utilizzate possiedono PASSWORD_HIDDEN."
            );
        }

        // 1 - Recupera dall'archivio l'istanza Credenziali richiesta
        String username = credenziali.getUsername();

        Credenziali credenzialiArchiviate =
                archivioCredenziali.get(username);

        if (credenzialiArchiviate == null) {
            throw new IllegalArgumentException(
                    "Le credenziali da aggiornare non esistono."
            );
        }

        // 2 - Crea una nuova versione delle credenziali archiviate,
        //     aggiornando la password e preservando il ruolo.
        Credenziali nuoveCredenzialiArchiviate = new Credenziali(
                username,
                credenziali.getPassword(),
                credenzialiArchiviate.getRuolo()
        );

        // 3 - Sostituisce l'oggetto archiviato con la versione aggiornata
        archivioCredenziali.put(
                username,
                nuoveCredenzialiArchiviate
        );
    }


    @Override
    public Credenziali findArchiviatoByUsername(String username) {

        Objects.requireNonNull(username);

        // Restituisce l'istanza appartenente all'archivio stesso, invece che una sua copia
        // Accedere direttamente all'oggetto archiviato può servire nelle collaborazioni tra DAO
        return archivioCredenziali.get(username);
    }


    // Crea una copia di lavoro delle credenziali
    private Credenziali creaCopiaLavoro(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        return new Credenziali(
                credenziali.getUsername(),
                credenziali.getPassword(),
                credenziali.getRuolo()
        );
    }
}
