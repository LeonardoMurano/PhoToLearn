package dao.inmemory;

import dao.interfacce.MessaggioDAO;
import dao.interfacce.inmemory.InMemoryMessaggioDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoAmatorialeDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoProfessionistaDAOPersistence;
import model.Conversazione;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;
import model.UtenteRegistrato;

import java.util.*;

public class InMemoryMessaggioDAO
        implements MessaggioDAO, InMemoryMessaggioDAOPersistence {

    private final InMemoryFotografoAmatorialeDAOPersistence fotografoAmatorialeDAOPersistence;
    private final InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence;

    private record ChiaveMessaggio(
            String emailAmatoriale,
            String emailProfessionista,
            int numeroMessaggio
    ) {}

    // Archivio dei archivioMessaggi completi
    private final Map<ChiaveMessaggio, Messaggio> archivioMessaggi = new HashMap<>();

    public InMemoryMessaggioDAO(
            InMemoryFotografoAmatorialeDAOPersistence fotografoAmatorialeDAOPersistence,
            InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence
    ) {
        this.fotografoAmatorialeDAOPersistence =
                Objects.requireNonNull(fotografoAmatorialeDAOPersistence);

        this.fotografoProfessionistaDAOPersistence =
                Objects.requireNonNull(fotografoProfessionistaDAOPersistence);
    }


    @Override
    public void registra(
            Messaggio messaggio,
            Conversazione conversazione
    ) {
        Objects.requireNonNull(messaggio);
        Objects.requireNonNull(conversazione);

        // Recupera i partecipanti canonici della conversazione
        FotografoAmatoriale amatorialeArchiviato =
                fotografoAmatorialeDAOPersistence.findArchiviatoByEmail(
                        conversazione.getMittente().getEmail()
                );

        FotografoProfessionista professionistaArchiviato =
                fotografoProfessionistaDAOPersistence.findArchiviatoByEmail(
                        conversazione.getDestinatario().getEmail()
                );

        if (amatorialeArchiviato == null || professionistaArchiviato == null) {
            throw new IllegalStateException(
                    "Impossibile registrare il messaggio: partecipante non presente."
            );
        }

        // Registra il messaggio utilizzando il mittente canonico
        registraERecuperaArchiviato(
                messaggio,
                amatorialeArchiviato,
                professionistaArchiviato
        );
    }


    @Override
    public Messaggio registraERecuperaArchiviato(
            Messaggio messaggio,
            FotografoAmatoriale amatorialeArchiviato,
            FotografoProfessionista professionistaArchiviato
    ) {
        Objects.requireNonNull(messaggio);
        Objects.requireNonNull(amatorialeArchiviato);
        Objects.requireNonNull(professionistaArchiviato);

        // Individua il mittente canonico
        UtenteRegistrato mittenteArchiviato =
                determinaMittenteArchiviato(
                        messaggio,
                        amatorialeArchiviato,
                        professionistaArchiviato
                );

        // Costruisce la chiave identificativa del messaggio
        ChiaveMessaggio chiave = new ChiaveMessaggio(
                amatorialeArchiviato.getEmail(),
                professionistaArchiviato.getEmail(),
                messaggio.getNumeroMessaggio()
        );

        // Verifica che il messaggio non sia già presente
        if (archivioMessaggi.containsKey(chiave)) {
            throw new IllegalStateException(
                    "Il messaggio è già presente nell'archivio."
            );
        }

        // Costruisce il messaggio completo da archiviare
        Messaggio messaggioArchiviato = new Messaggio(
                messaggio.getNumeroMessaggio(),
                mittenteArchiviato,
                messaggio.getContenuto(),
                messaggio.getDataOrarioInvio()
        );

        // Archivia il messaggio
        archivioMessaggi.put(chiave, messaggioArchiviato);

        return messaggioArchiviato;
    }

    @Override
    public List<Messaggio> recuperaMessaggi(
            FotografoAmatoriale amatoriale,
            FotografoProfessionista professionista
    ) {
        Objects.requireNonNull(amatoriale);
        Objects.requireNonNull(professionista);

        List<Messaggio> risultato = new ArrayList<>();

        // Ricostruisce i messaggi della conversazione
        for (Map.Entry<ChiaveMessaggio, Messaggio> entry : archivioMessaggi.entrySet()) {

            ChiaveMessaggio chiave = entry.getKey();

            if (chiave.emailAmatoriale().equals(amatoriale.getEmail())
                    && chiave.emailProfessionista().equals(professionista.getEmail())) {

                Messaggio messaggioArchiviato = entry.getValue();

                UtenteRegistrato mittente = determinaMittenteLavoro(
                        messaggioArchiviato,
                        amatoriale,
                        professionista
                );

                Messaggio messaggio = new Messaggio(
                        messaggioArchiviato.getNumeroMessaggio(),
                        mittente,
                        messaggioArchiviato.getContenuto(),
                        messaggioArchiviato.getDataOrarioInvio()
                );

                risultato.add(messaggio);
            }
        }

        // Ordina i messaggi secondo il numero progressivo
        risultato.sort(
                Comparator.comparingInt(Messaggio::getNumeroMessaggio)
        );

        return risultato;
    }


    /** determinaMittenteArchiviato, determinaMittenteLavoro sono sostanzialmente identici:
     *  mantenerli separati rende il codice più leggibile, dato che operano su oggetti
     *  che svolgono una funzione diversa nel sistema
     *  (nel primo metodo l'oggetto appartiene all'archivio, nel secondo è una copia di lavoro).
     *
     */

    private UtenteRegistrato determinaMittenteArchiviato(
            Messaggio messaggio,
            FotografoAmatoriale amatorialeArchiviato,
            FotografoProfessionista professionistaArchiviato
    ) {
        String emailMittente = messaggio.getMittente().getEmail();

        if (emailMittente.equals(amatorialeArchiviato.getEmail())) {
            return amatorialeArchiviato;
        }

        if (emailMittente.equals(professionistaArchiviato.getEmail())) {
            return professionistaArchiviato;
        }

        throw new IllegalArgumentException(
                "Il mittente del messaggio non partecipa alla conversazione."
        );
    }

    private UtenteRegistrato determinaMittenteLavoro(
            Messaggio messaggioArchiviato,
            FotografoAmatoriale amatoriale,
            FotografoProfessionista professionista
    ) {
        String emailMittente = messaggioArchiviato.getMittente().getEmail();

        if (emailMittente.equals(amatoriale.getEmail())) {
            return amatoriale;
        }

        if (emailMittente.equals(professionista.getEmail())) {
            return professionista;
        }

        throw new IllegalStateException(
                "Il mittente del messaggio archiviato non partecipa alla conversazione."
        );
    }
}
