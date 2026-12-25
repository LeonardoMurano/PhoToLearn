package dao.inmemory;

import dao.interfacce.ConversazioneDAO;
import dao.interfacce.inmemory.InMemoryFotografoAmatorialeDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoProfessionistaDAOPersistence;
import dao.interfacce.inmemory.InMemoryMessaggioDAOPersistence;
import model.Conversazione;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;
import model.Messaggio;

import java.util.*;

public class InMemoryConversazioneDAO implements ConversazioneDAO {

    private final InMemoryMessaggioDAOPersistence messaggioDAOPersistence;
    private final InMemoryFotografoAmatorialeDAOPersistence fotografoAmatorialeDAOPersistence;
    private final InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence;

    private record ChiaveConversazione(
            String emailAmatoriale,
            String emailProfessionista
    ) {}

    // Archivio delle archivioConversazioni complete
    private final Map<ChiaveConversazione, Conversazione> archivioConversazioni = new HashMap<>();


    public InMemoryConversazioneDAO(
            InMemoryMessaggioDAOPersistence messaggioDAOPersistence,
            InMemoryFotografoAmatorialeDAOPersistence fotografoAmatorialeDAOPersistence,
            InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAOPersistence
    ) {
        this.messaggioDAOPersistence =
                Objects.requireNonNull(messaggioDAOPersistence);

        this.fotografoAmatorialeDAOPersistence =
                Objects.requireNonNull(fotografoAmatorialeDAOPersistence);

        this.fotografoProfessionistaDAOPersistence =
                Objects.requireNonNull(fotografoProfessionistaDAOPersistence);
    }

    @Override
    public Conversazione findByPartecipanti(
            FotografoAmatoriale amatoriale,
            FotografoProfessionista professionista
    ) {
        Objects.requireNonNull(amatoriale);
        Objects.requireNonNull(professionista);

        // Individua la conversazione nell'archivio
        ChiaveConversazione chiave = new ChiaveConversazione(
                amatoriale.getEmail(),
                professionista.getEmail()
        );

        Conversazione conversazioneArchiviata = archivioConversazioni.get(chiave);

        if (conversazioneArchiviata == null) {
            return null;
        }

        // Ricostruisce una copia di lavoro della conversazione
        return ricostruisciConversazione(conversazioneArchiviata);
    }

    @Override
    public void registraConPrimoMessaggio(
            Conversazione conversazione,
            Messaggio primoMessaggio
    ) {
        Objects.requireNonNull(conversazione);
        Objects.requireNonNull(primoMessaggio);

        // Individua la conversazione attraverso i partecipanti
        ChiaveConversazione chiave = new ChiaveConversazione(
                conversazione.getMittente().getEmail(),
                conversazione.getDestinatario().getEmail()
        );

        // Verifica che la conversazione non sia già presente
        if (archivioConversazioni.containsKey(chiave)) {
            throw new IllegalStateException(
                    "Esiste già una conversazione tra i partecipanti."
            );
        }

        // Verifica che la conversazione ricevuta sia vuota
        if (!conversazione.getMessaggi().isEmpty()) {
            throw new IllegalArgumentException(
                    "La conversazione deve essere vuota."
            );
        }

        // Recupera i riferimenti canonici dei partecipanti
        FotografoAmatoriale amatorialeArchiviato =
                fotografoAmatorialeDAOPersistence.findArchiviatoByEmail(
                        chiave.emailAmatoriale()
                );

        FotografoProfessionista professionistaArchiviato =
                fotografoProfessionistaDAOPersistence.findArchiviatoByEmail(
                        chiave.emailProfessionista()
                );

        if (amatorialeArchiviato == null || professionistaArchiviato == null) {
            throw new IllegalStateException(
                    "Impossibile registrare la conversazione: partecipante non presente."
            );
        }

        // Registra il messaggio e recupera il riferimento alla sua istanza archiviata
        Messaggio messaggioArchiviato =
                messaggioDAOPersistence.registraERecuperaArchiviato(
                        primoMessaggio,
                        amatorialeArchiviato,
                        professionistaArchiviato
                );

        // Costruisce la conversazione completa da conservare nell'archivio
        Conversazione conversazioneArchiviata = new Conversazione(
                amatorialeArchiviato,
                professionistaArchiviato,
                conversazione.getDataOrarioCreazione(),
                List.of(messaggioArchiviato)
        );

        // Archivia la conversazione
        archivioConversazioni.put(chiave, conversazioneArchiviata);
    }

    @Override
    public List<Conversazione> findByFotografoProfessionista(
            FotografoProfessionista professionista
    ) {
        Objects.requireNonNull(professionista);

        List<Conversazione> risultato = new ArrayList<>();

        // Esamina le archivioConversazioni archiviate
        for (Conversazione conversazioneArchiviata : archivioConversazioni.values()) {

            // Considera esclusivamente quelle indirizzate al professionista
            if (conversazioneArchiviata.getDestinatario().getEmail()
                    .equals(professionista.getEmail())) {

                // Ricostruisce una copia di lavoro
                risultato.add(
                        ricostruisciConversazione(conversazioneArchiviata)
                );
            }
        }

        return risultato;
    }

    private Conversazione ricostruisciConversazione(
            Conversazione conversazioneArchiviata
    ) {
        // Recupera le chiavi dei partecipanti
        String emailAmatoriale =
                conversazioneArchiviata.getMittente().getEmail();

        String emailProfessionista =
                conversazioneArchiviata.getDestinatario().getEmail();

        // Recupera copie di lavoro dei partecipanti
        FotografoAmatoriale amatoriale =
                fotografoAmatorialeDAOPersistence.findByEmail(
                        emailAmatoriale
                );

        FotografoProfessionista professionista =
                fotografoProfessionistaDAOPersistence.findByEmail(
                        emailProfessionista
                );

        if (amatoriale == null || professionista == null) {
            throw new IllegalStateException(
                    "Impossibile ricostruire la conversazione: partecipante non presente."
            );
        }

        // Recupera copie di lavoro dei messaggi che compongono la conversazione

        List<Messaggio> messaggi =
                messaggioDAOPersistence.recuperaMessaggi(
                        amatoriale,
                        professionista
                );

        // Costruisce la copia completa della conversazione
        return new Conversazione(
                amatoriale,
                professionista,
                conversazioneArchiviata.getDataOrarioCreazione(),
                messaggi
        );
    }
}
