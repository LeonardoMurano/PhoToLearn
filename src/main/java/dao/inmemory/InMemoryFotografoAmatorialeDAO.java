package dao.inmemory;

import dao.interfacce.FotografoAmatorialeDAO;
import dao.interfacce.inmemory.InMemoryCredenzialiDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoAmatorialeDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoProfessionistaDAOPersistence;
import model.Credenziali;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class InMemoryFotografoAmatorialeDAO implements
        FotografoAmatorialeDAO,
        InMemoryFotografoAmatorialeDAOPersistence {

    private final InMemoryCredenzialiDAOPersistence credenzialiDAOPersistence;
    private final InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence;

    // Archivio dei profili amatoriali, indicizzati tramite email.
    private final Map<String, FotografoAmatoriale> archivioFotografiAmatoriali = new LinkedHashMap<>();


    public InMemoryFotografoAmatorialeDAO(
            InMemoryCredenzialiDAOPersistence credenzialiDAOPersistence,
            InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence
    ) {
        this.credenzialiDAOPersistence =
                Objects.requireNonNull(credenzialiDAOPersistence);

        this.fotografoProfessionistaDAOPersistence =
                Objects.requireNonNull(fotografoProfessionistaDAOPersistence);
    }


    @Override
    public FotografoAmatoriale findByCredentials(Credenziali credenziali) {

        Objects.requireNonNull(credenziali);

        String username = credenziali.getUsername();

        // 1 - Cerca il profilo associato allo username nell'archivio
        FotografoAmatoriale profiloArchiviato =
                archivioFotografiAmatoriali.values().stream()
                        .filter(profilo -> profilo.getCredenziali()
                                .getUsername().equals(username))
                        .findFirst()
                        .orElse(null);

        if (profiloArchiviato == null) {
            return null;
        }

        // 2 - Recupera una copia di lavoro delle Credenziali composte dal FotografoAmatoriale
        //     Garantisce che le Credenziali composte da FotografoAmatoriale siano la versione più aggiornata
        Credenziali credenzialiLavoro =
                credenzialiDAOPersistence.findByUsername(username);

        // 3 - Ricostruisce una copia di lavoro completa del profilo.
        return ricostruisciProfilo(
                profiloArchiviato,
                credenzialiLavoro
        );
    }


    @Override
    public void registra(FotografoAmatoriale profilo) {

        Objects.requireNonNull(profilo);

        if (existsByEmail(profilo.getEmail())) {
            throw new IllegalArgumentException(
                    "Esiste già un profilo amatoriale associato a questa email."
            );
        }

        Credenziali credenziali = Objects.requireNonNull(
                profilo.getCredenziali(),
                "Le credenziali del profilo non possono essere null."
        );

        // 1 - Registra le credenziali
        credenzialiDAOPersistence.registra(credenziali);

        // 2 - Recupera le credenziali archiviate: il FotografoAmatoriale archiviato,
        //     compone l'istanza di Credenziali archiviata (!= dalla copia di lavoro passata come parametro)
        Credenziali credenzialiArchiviate =
                credenzialiDAOPersistence.findArchiviatoByUsername(
                        credenziali.getUsername()
                );

        // 3 - Ricostruisce le associazioni con i professionisti archiviati.
        List<FotografoProfessionista> professionistiArchiviati =
                recuperaProfessionistiAssociati(profilo, true);

        // 4 - Crea il profilo da archiviare.
        FotografoAmatoriale profiloArchiviato =
                creaProfiloArchiviato(
                        profilo,
                        credenzialiArchiviate,
                        professionistiArchiviati
                );

        // 5 - Inserisce il profilo nell'archivio.
        archivioFotografiAmatoriali.put(
                profiloArchiviato.getEmail(),
                profiloArchiviato
        );
    }


    @Override
    public void aggiorna(FotografoAmatoriale profiloAggiornato) {

        // 1 - Verifica la validità del profiloAggiornato

        Objects.requireNonNull(profiloAggiornato);

        FotografoAmatoriale profiloArchiviato =
                archivioFotografiAmatoriali.get(profiloAggiornato.getEmail());

        if (profiloArchiviato == null) {
            throw new IllegalArgumentException(
                    "Il profilo amatoriale da aggiornare non esiste."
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

        // 3 - Recupera le credenziali aggiornate dall'archivio: il FotografoAmatoriale archiviato,
        //     compone l'istanza di Credenziali archiviata (!= dalla copia di lavoro passata come parametro)
        Credenziali credenzialiArchiviate =
                credenzialiDAOPersistence.findArchiviatoByUsername(
                        credenzialiAggiornate.getUsername()
                );

        /** 4 - Recupera la lista di FotografiProfessionisti per i quali il FotografoAmatoriale
         *     da aggiornare possiede notifiche attive.
         *     La lista di riferimenti presente in profiloAggiornato viene ignorata,
         *     dato che aggiorna() non è responsabile dell'aggiornamento
         *     di tale attributo dello stato interno di FotografoAmatoriale.
         */
        List<FotografoProfessionista> professionistiArchiviati =
                recuperaProfessionistiAssociati(profiloArchiviato, true);

        // 5 - Ricostruisce il profilo archiviato (preservando la lista listaFotProNotificheAttive).
        FotografoAmatoriale nuovoProfiloArchiviato =
                creaProfiloArchiviato(
                        profiloAggiornato,
                        credenzialiArchiviate,
                        professionistiArchiviati
                );

        // 6 - Sostituisce il profilo nell'archivio
        archivioFotografiAmatoriali.put(
                nuovoProfiloArchiviato.getEmail(),
                nuovoProfiloArchiviato
        );
    }


    @Override
    public void attivaNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        validaEmailNotifiche(emailAmatoriale, emailProfessionista);

        // 1 - Recupera i due profili archiviati
        FotografoAmatoriale amatoriale =
                findArchiviatoByEmail(emailAmatoriale);

        FotografoProfessionista professionista =
                fotografoProfessionistaDAOPersistence.findArchiviatoByEmail(
                        emailProfessionista
                );

        if (amatoriale == null || professionista == null) {
            throw new IllegalArgumentException(
                    "Uno dei profili indicati non esiste."
            );
        }

        // 2 - Attiva le notifiche verso il FotografoProfessionista.
        amatoriale.attivaNotificheVerso(professionista);
    }


    @Override
    public void disattivaNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        validaEmailNotifiche(emailAmatoriale, emailProfessionista);

        // 1 - Recupera i due profili archiviati
        FotografoAmatoriale amatoriale =
                findArchiviatoByEmail(emailAmatoriale);

        FotografoProfessionista professionista =
                fotografoProfessionistaDAOPersistence.findArchiviatoByEmail(
                        emailProfessionista
                );

        if (amatoriale == null || professionista == null) {
            throw new IllegalArgumentException(
                    "Uno dei profili indicati non esiste."
            );
        }

        // 2 - Disattiva le notifiche verso il FotografoProfessionista
        amatoriale.disattivaNotificheVerso(emailProfessionista);
    }


    private void validaEmailNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        Objects.requireNonNull(emailAmatoriale);
        Objects.requireNonNull(emailProfessionista);

        if (emailAmatoriale.isBlank() || emailProfessionista.isBlank()) {
            throw new IllegalArgumentException(
                    "Le email dei fotografi non possono essere vuote."
            );
        }
    }


    @Override
    public List<FotografoAmatoriale> findAmatorialiConNotificheAttiveVerso(
            String emailProfessionista
    ) {
        Objects.requireNonNull(emailProfessionista);

        if (emailProfessionista.isBlank()) {
            throw new IllegalArgumentException(
                    "L'email del fotografo professionista non può essere vuota."
            );
        }

        List<FotografoAmatoriale> listaAmatoriali = new ArrayList<>();

        // 1 - Cerca nell'archivio gli amatoriali con notifiche attive
        //     verso il professionista indicato
        for (FotografoAmatoriale profiloArchiviato :
                archivioFotografiAmatoriali.values()) {

            if (profiloArchiviato.haNotificheAttiveVerso(emailProfessionista)) {

                // 2 - Recupera una copia delle Credenziali archiviate
                Credenziali credenzialiLavoro =
                        credenzialiDAOPersistence.findByUsername(
                                profiloArchiviato.getCredenziali().getUsername()
                        );

                // 3 - Ricostruisce una copia di lavoro del profilo
                listaAmatoriali.add(
                        ricostruisciProfilo(
                                profiloArchiviato,
                                credenzialiLavoro
                        )
                );
            }
        }

        return listaAmatoriali;
    }


    @Override
    public boolean existsByEmail(String email) {

        Objects.requireNonNull(email);

        return archivioFotografiAmatoriali.containsKey(email);
    }


    @Override
    public FotografoAmatoriale findArchiviatoByEmail(String email) {

        Objects.requireNonNull(email);

        // Restituisce l'istanza appartenente all'archivio stesso, invece che una sua copia
        // Accedere direttamente all'oggetto archiviato può servire nelle collaborazioni tra DAO
        return archivioFotografiAmatoriali.get(email);
    }


    @Override
    public FotografoAmatoriale findByEmail(String email) {

        Objects.requireNonNull(email);

        // 1 - Recupera dall'archivio il profilo richiesto.
        FotografoAmatoriale profiloArchiviato =
                archivioFotografiAmatoriali.get(email);

        if (profiloArchiviato == null) {
            return null;
        }

        // 2 - Recupera una copia delle Credenziali archiviate
        Credenziali credenzialiLavoro =
                credenzialiDAOPersistence.findByUsername(
                        profiloArchiviato.getCredenziali().getUsername()
                );

        // 3 - Restituisce una copia di lavoro completa.
        return ricostruisciProfilo(
                profiloArchiviato,
                credenzialiLavoro
        );
    }


    /**
     * Crea un profilo da archiviare, associandogli le credenziali
     * e i riferimenti canonici ai professionisti.
     */
    private FotografoAmatoriale creaProfiloArchiviato(
            FotografoAmatoriale profilo,
            Credenziali credenziali,
            List<FotografoProfessionista> professionistiArchiviati
    ) {

        Objects.requireNonNull(profilo);
        Objects.requireNonNull(credenziali);
        Objects.requireNonNull(professionistiArchiviati);

        return new FotografoAmatoriale(
                profilo.getNome(),
                profilo.getCognome(),
                profilo.getEmail(),
                profilo.getDataNascita(),
                credenziali,
                professionistiArchiviati
        );
    }


    /**
     * Ricostruisce una copia di lavoro del profilo amatoriale,
     * recuperando le associazioni con i professionisti aggiornati.
     */
    private FotografoAmatoriale ricostruisciProfilo(
            FotografoAmatoriale profiloArchiviato,
            Credenziali credenziali
    ) {

        Objects.requireNonNull(profiloArchiviato);
        Objects.requireNonNull(credenziali);

        // Recupera le associazioni aggiornate con i professionisti
        List<FotografoProfessionista> professionisti =
                recuperaProfessionistiAssociati(
                        profiloArchiviato,
                        false
                );

        return new FotografoAmatoriale(
                profiloArchiviato.getNome(),
                profiloArchiviato.getCognome(),
                profiloArchiviato.getEmail(),
                profiloArchiviato.getDataNascita(),
                credenziali,
                professionisti
        );
    }


    /**
     * Recupera i professionisti per i quali il FotografoAmatoriale possiede notifiche attive
     *
     * @param profiloAmatoriale profilo dal quale ricavare le associazioni
     * @param recuperaArchiviati true per le istanze archiviate,
     *                           false per le copie di lavoro
     */
    private List<FotografoProfessionista> recuperaProfessionistiAssociati(
            FotografoAmatoriale profiloAmatoriale,
            boolean recuperaArchiviati
    ) {

        Objects.requireNonNull(profiloAmatoriale);

        List<FotografoProfessionista> professionisti = new ArrayList<>();

        // 1 - Recupera lista di FotografiProfessionisti per i quali profiloAmatoriale possiede notifiche attive
        for (FotografoProfessionista professionistaAssociato :
                profiloAmatoriale.getListaFotProNotificheAttive()) {

            String email = professionistaAssociato.getEmail();

            FotografoProfessionista professionista;

            /** 2 - Recupera l'istanza aggiornata del Fotografoprofessionista i-esimo dall'apposito archivio
             *     - se recuperaArchiviati==true, restituisce l'istanza archiviata di FotografoProfessionista
             *     - se recuperaArchiviati==false, restituisce una copia di lavoro del FotografoProfessionista
             *     Il primo caso serve se il FotografoAmatoriale da recuperare è destinato all'archiviazione.
             */

            if (recuperaArchiviati) {
                professionista =
                        fotografoProfessionistaDAOPersistence.findArchiviatoByEmail(
                                email
                        );
            } else {
                professionista =
                        fotografoProfessionistaDAOPersistence.findByEmail(
                                email
                        );
            }

            if (professionista == null) {
                throw new IllegalStateException(
                        "Impossibile recuperare il professionista associato "
                                + "alle notifiche: " + email
                );
            }

            professionisti.add(professionista);
        }

        return professionisti;
    }
}
