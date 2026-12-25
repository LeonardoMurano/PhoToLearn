package dao.inmemory;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import dao.interfacce.FotografoProfessionistaDAO;
import dao.interfacce.inmemory.InMemoryCredenzialiDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografiaDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoProfessionistaDAOPersistence;
import model.Credenziali;
import model.Fotografia;
import model.FotografoProfessionista;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class InMemoryFotografoProfessionistaDAO implements
        FotografoProfessionistaDAO,
        InMemoryFotografoProfessionistaDAOPersistence {

    private final InMemoryCredenzialiDAOPersistence credenzialiDAOPersistence;
    private final InMemoryFotografiaDAOPersistence fotografiaDAOPersistence;

    // Archivio dei profili professionisti, indicizzati tramite email.
    private final Map<String, FotografoProfessionista> archivioFotografiProfessionisti = new LinkedHashMap<>();


    public InMemoryFotografoProfessionistaDAO(
            InMemoryCredenzialiDAOPersistence inMemoryCredenzialiDAO,
            InMemoryFotografiaDAOPersistence inMemoryFotografiaDAO
    ) {
        this.credenzialiDAOPersistence =
                Objects.requireNonNull(inMemoryCredenzialiDAO);

        this.fotografiaDAOPersistence =
                Objects.requireNonNull(inMemoryFotografiaDAO);
    }


    @Override
    public FotografoProfessionista findByCredentials(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        String username = credenziali.getUsername();

        // 1 - Cerca il profilo associato allo username nell'archivio
        FotografoProfessionista profiloArchiviato =
                archivioFotografiProfessionisti.values().stream()
                        .filter(profilo -> profilo.getCredenziali()
                                .getUsername().equals(username))
                        .findFirst()
                        .orElse(null);

        if (profiloArchiviato == null) {
            return null;
        }

        // 2 - Recupera una copia di lavoro delle Credenziali composte dal FotografoProfessionista
        //     Garantisce che le Credenziali composte da FotografoProfessionista siano la versione più aggiornata
        Credenziali credenzialiLavoro =
                credenzialiDAOPersistence.findByUsername(username);

        // 3 - Ricostruisce una copia di lavoro completa del profilo.
        return ricostruisciProfilo(
                profiloArchiviato,
                credenzialiLavoro,
                true
        );
    }

    @Override
    public void registra(FotografoProfessionista profilo) {

        Objects.requireNonNull(profilo);

        if (existsByEmail(profilo.getEmail())) {
            throw new IllegalArgumentException(
                    "Esiste già un profilo professionista associato a questa email."
            );
        }

        Credenziali credenziali = Objects.requireNonNull(
                profilo.getCredenziali(),
                "Le credenziali del profilo non possono essere null."
        );

        // 1 - Registra le credenziali
        credenzialiDAOPersistence.registra(credenziali);

        // 2 - Recupera le credenziali archiviate: il FotografoProfessionista archiviato,
        //     compone l'istanza di Credenziali archiviata (!= dalla copia di lavoro passata come parametro)
        Credenziali credenzialiArchiviate =
                credenzialiDAOPersistence.findArchiviatoByUsername(
                        credenziali.getUsername()
                );

        // 3 - Crea l'oggetto FotografoProfessionista da archiviare
        FotografoProfessionista profiloArchiviato =
                ricostruisciProfilo(
                        profilo,
                        credenzialiArchiviate,
                        false
                );

        // 4 - Inserisce profiloArchiviato nell'archivio
        archivioFotografiProfessionisti.put(
                profiloArchiviato.getEmail(),
                profiloArchiviato
        );
    }

    @Override
    public void aggiorna(FotografoProfessionista profiloAggiornato) {

        // 1 - Verifica la validità del profiloAggiornato

        Objects.requireNonNull(profiloAggiornato);

        FotografoProfessionista profiloArchiviato =
                archivioFotografiProfessionisti.get(profiloAggiornato.getEmail());

        if (profiloArchiviato == null) {
            throw new IllegalArgumentException(
                    "Il profilo professionista da aggiornare non esiste."
            );
        }

        Credenziali credenzialiAggiornate = Objects.requireNonNull(
                profiloAggiornato.getCredenziali(),
                "Le credenziali del profilo non possono essere null."
        );

        // Lo username non può essere modificato durante l'aggiornamento
        if (!profiloArchiviato.getCredenziali().getUsername()
                .equals(credenzialiAggiornate.getUsername())) {

            throw new IllegalArgumentException(
                    "Non è possibile modificare lo username del profilo."
            );
        }

        // 2 - Aggiorna le credenziali composte da profiloAggiornato
        credenzialiDAOPersistence.aggiornaPassword(
                credenzialiAggiornate
        );

        // 3 - Recupera le credenziali aggiornate dall'archivio: il FotografoProfessionista archiviato,
        //     compone l'istanza di Credenziali archiviata (!= dalla copia di lavoro passata come parametro)
        Credenziali credenzialiArchiviate =
                credenzialiDAOPersistence.findArchiviatoByUsername(
                        credenzialiAggiornate.getUsername()
                );

        // 4 - Ricostruisce il profilo aggiornato
        FotografoProfessionista nuovoProfiloArchiviato =
                ricostruisciProfilo(
                        profiloAggiornato,
                        credenzialiArchiviate,
                        false
                );

        // 5 - Sostituisce il profilo nell'archivio
        archivioFotografiProfessionisti.put(
                nuovoProfiloArchiviato.getEmail(),
                nuovoProfiloArchiviato
        );
    }

    @Override
    public List<FotografoProfessionista> findPagina(
            int numeroPagina,
            int dimensionePagina
    ) {

        // 1 - Verifica la validità di numeroPagina e dimensionePagina
        if (numeroPagina < 0) {
            throw new IllegalArgumentException(
                    "Il numero della pagina non può essere negativo."
            );
        }

        if (dimensionePagina <= 0) {
            throw new IllegalArgumentException(
                    "La dimensione della pagina deve essere positiva."
            );
        }

        // 2 - Calcola l'indice iniziale della pagina da recuperare
        long offset = (long) numeroPagina * dimensionePagina;

        List<FotografoProfessionista> profili =
                new ArrayList<>(archivioFotografiProfessionisti.values());

        if (offset >= profili.size()) {
            return List.of();
        }

        int indiceIniziale = (int) offset;

        // 3 - Calcola l'indice finale della pagina da recuperare
        int indiceFinale = Math.min(
                indiceIniziale + dimensionePagina,
                profili.size()
        );

        List<FotografoProfessionista> pagina = new ArrayList<>();

        // 4 - Ricostruisce i soli profili (parzialmente) appartenenti alla pagina richiesta.
        for (int i = indiceIniziale; i < indiceFinale; i++) {

            FotografoProfessionista profiloArchiviato = profili.get(i);

            Credenziali credenzialiLavoro =
                    credenzialiDAOPersistence.findByUsername(
                            profiloArchiviato.getCredenziali().getUsername()
                    );

            pagina.add(
                    ricostruisciProfilo(
                            profiloArchiviato,
                            credenzialiLavoro,
                            false
                    )
            );
        }

        // 5 - Restituisce la pagina ricostruita
        return pagina;
    }

    @Override
    public boolean existsByEmail(String email) {

        Objects.requireNonNull(email);

        return archivioFotografiProfessionisti.containsKey(email);
    }

    @Override
    public FotografoProfessionista findArchiviatoByEmail(String email) {

        Objects.requireNonNull(email);

        // Restituisce l'istanza appartenente all'archivio stesso, invece che una sua copia
        // Accedere direttamente all'oggetto archiviato può servire nelle collaborazioni tra DAO
        return archivioFotografiProfessionisti.get(email);
    }

    @Override
    public FotografoProfessionista findByEmail(String email) {

        Objects.requireNonNull(email);

        // 1 - Recupera dall'archivio, l'oggetto FotografoProfessionista richiesto
        FotografoProfessionista profiloArchiviato =
                archivioFotografiProfessionisti.get(email);

        if (profiloArchiviato == null) {
            return null;
        }

        // 2 - Se presente in archivio, recupera una copia di lavoro delle Credenziali che compone
        Credenziali credenzialiLavoro =
                credenzialiDAOPersistence.findByUsername(
                        profiloArchiviato.getCredenziali().getUsername()
                );

        // 3 - Restituisce una copia di lavoro parziale (senza fotografie) del FotografoProfessionista richiesto
        return ricostruisciProfilo(
                profiloArchiviato,
                credenzialiLavoro,
                false
        );
    }

    /** Ricostruisce un profilo professionista a partire dai dati archiviati:
     *  - se caricaFotografie == true  -> profilo completo
     *  - se caricaFotografie == false -> profilo parziale
     */
    private FotografoProfessionista ricostruisciProfilo(
            FotografoProfessionista profiloArchiviato,
            Credenziali credenziali,
            boolean caricaFotografie
    ) {

        Objects.requireNonNull(profiloArchiviato);
        Objects.requireNonNull(credenziali);

        List<Fotografia> fotografie;

        // 1 - Se il profilo da ricostruire deve essere completo,
        //     recupera le fotografie composte dal FotografoProfessionista
        if (caricaFotografie) {
            fotografie = fotografiaDAOPersistence.findByFotografo(
                    profiloArchiviato.getEmail()
            );
        } else {
            fotografie = null;
        }

        // 2 - Costruisce bean di dominio necessario alla costruzione di un FotografoProfessionista
        InizializzazioneProfiloProfessionistaBean datiSpecifici =
                new InizializzazioneProfiloProfessionistaBean(
                        profiloArchiviato.getDescrizioneProfilo(),
                        profiloArchiviato.getTematiche(),
                        fotografie
                );

        // 3 - Costruisce l'oggetto FotografoProfessionista
        return new FotografoProfessionista(
                profiloArchiviato.getNome(),
                profiloArchiviato.getCognome(),
                profiloArchiviato.getEmail(),
                profiloArchiviato.getDataNascita(),
                credenziali,
                datiSpecifici
        );
    }
}
