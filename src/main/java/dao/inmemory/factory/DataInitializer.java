package dao.inmemory.factory;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import dao.interfacce.*;
import model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class DataInitializer {

    private final CredenzialiDAO credenzialiDAO;
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final ConversazioneDAO conversazioneDAO;
    private final MessaggioDAO messaggioDAO;

    private static final String PASSWORD_DEFAULT = "test1234";


    public DataInitializer(
            CredenzialiDAO credenzialiDAO,
            FotografoAmatorialeDAO fotografoAmatorialeDAO,
            FotografoProfessionistaDAO fotografoProfessionistaDAO,
            ConversazioneDAO conversazioneDAO,
            MessaggioDAO messaggioDAO
    ) {
        this.credenzialiDAO = Objects.requireNonNull(credenzialiDAO);
        this.fotografoAmatorialeDAO = Objects.requireNonNull(fotografoAmatorialeDAO);
        this.fotografoProfessionistaDAO = Objects.requireNonNull(fotografoProfessionistaDAO);
        this.conversazioneDAO = Objects.requireNonNull(conversazioneDAO);
        this.messaggioDAO = Objects.requireNonNull(messaggioDAO);
    }

    public void initialize() {

        inizializzaFotografiAmatoriali();
        inizializzaFotografiProfessionisti();
        inizializzaNotifiche();
        inizializzaConversazioni();
    }


    // -----------------------------------------------------
    // 1. Fotografi amatoriali
    // -----------------------------------------------------

    private void inizializzaFotografiAmatoriali() {

        registraAmatoriale(
                "Mario", "Rossi", "mario.rossi@example.com",
                "mario.rossi", LocalDate.of(2000, 5, 12)
        );

        registraAmatoriale(
                "Anna", "Bianchi", "anna.bianchi@example.com",
                "anna.bianchi", LocalDate.of(1998, 9, 23)
        );

        registraAmatoriale(
                "Paolo", "Neri", "paolo.neri@example.com",
                "paolo.neri", LocalDate.of(2001, 2, 14)
        );

        registraAmatoriale(
                "Francesca", "Galli", "francesca.galli@example.com",
                "francesca.galli", LocalDate.of(1997, 7, 30)
        );

        registraAmatoriale(
                "Marco", "Ferrari", "marco.ferrari@example.com",
                "marco.ferrari", LocalDate.of(1999, 12, 5)
        );
    }

    private void registraAmatoriale(
            String nome,
            String cognome,
            String email,
            String username,
            LocalDate dataNascita
    ) {
        Credenziali credenziali = new Credenziali(
                username,
                PASSWORD_DEFAULT,
                Ruolo.FOTOGRAFOAMATORIALE
        );

        FotografoAmatoriale fotografo = new FotografoAmatoriale(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali
        );

        fotografoAmatorialeDAO.registra(fotografo);
    }


    // -----------------------------------------------------
    // 2. Fotografi professionisti
    // -----------------------------------------------------

    private void inizializzaFotografiProfessionisti() {

        registraProfessionista(
                "Luca", "Verdi", "luca.verdi@example.com",
                "luca.verdi", LocalDate.of(1985, 3, 17),
                "Fotografo specializzato in paesaggi e fotografia naturalistica.",
                Set.of(Tematica.PAESAGGIO, Tematica.STREET_PHOTOGRAPHY)
        );

        registraProfessionista(
                "Giulia", "Neri", "giulia.neri@example.com",
                "giulia.neri", LocalDate.of(1990, 11, 8),
                "Fotografa specializzata in ritratti e fotografia urbana.",
                Set.of(Tematica.RITRATTO, Tematica.STREET_PHOTOGRAPHY)
        );

        registraProfessionista(
                "Andrea", "Conti", "andrea.conti@example.com",
                "andrea.conti", LocalDate.of(1982, 6, 21),
                "Fotografo specializzato in architettura e fotografia urbana.",
                Set.of(Tematica.ARCHITETTURA, Tematica.STREET_PHOTOGRAPHY)
        );

        registraProfessionista(
                "Sara", "Romano", "sara.romano@example.com",
                "sara.romano", LocalDate.of(1992, 4, 15),
                "Fotografa specializzata in macrofotografia e natura.",
                Set.of(Tematica.MACRO, Tematica.NATURA)
        );

        registraProfessionista(
                "Matteo", "Russo", "matteo.russo@example.com",
                "matteo.russo", LocalDate.of(1988, 9, 3),
                "Fotografo specializzato in astrofotografia e paesaggi notturni.",
                Set.of(Tematica.ASTROFOTOGRAFIA, Tematica.PAESAGGIO)
        );
    }

    private void registraProfessionista(
            String nome,
            String cognome,
            String email,
            String username,
            LocalDate dataNascita,
            String descrizione,
            Set<Tematica> tematiche
    ) {
        Credenziali credenziali = new Credenziali(
                username,
                PASSWORD_DEFAULT,
                Ruolo.FOTOGRAFOPROFESSIONISTA
        );

        InizializzazioneProfiloProfessionistaBean datiSpecifici =
                new InizializzazioneProfiloProfessionistaBean(
                        descrizione,
                        tematiche,
                        null
                );

        FotografoProfessionista fotografo = new FotografoProfessionista(
                nome,
                cognome,
                email,
                dataNascita,
                credenziali,
                datiSpecifici
        );

        fotografoProfessionistaDAO.registra(fotografo);
    }


    // -----------------------------------------------------
    // 3. Notifiche attive
    // -----------------------------------------------------

    private void inizializzaNotifiche() {

        // Mario Rossi
        attivaNotifiche("mario.rossi@example.com", "luca.verdi@example.com");
        attivaNotifiche("mario.rossi@example.com", "giulia.neri@example.com");
        attivaNotifiche("mario.rossi@example.com", "matteo.russo@example.com");

        // Anna Bianchi
        attivaNotifiche("anna.bianchi@example.com", "luca.verdi@example.com");
        attivaNotifiche("anna.bianchi@example.com", "sara.romano@example.com");

        // Paolo Neri
        attivaNotifiche("paolo.neri@example.com", "giulia.neri@example.com");
        attivaNotifiche("paolo.neri@example.com", "andrea.conti@example.com");

        // Francesca Galli
        attivaNotifiche("francesca.galli@example.com", "giulia.neri@example.com");
        attivaNotifiche("francesca.galli@example.com", "sara.romano@example.com");
        attivaNotifiche("francesca.galli@example.com", "matteo.russo@example.com");

        // Marco Ferrari
        attivaNotifiche("marco.ferrari@example.com", "luca.verdi@example.com");
        attivaNotifiche("marco.ferrari@example.com", "andrea.conti@example.com");
    }

    private void attivaNotifiche(
            String emailAmatoriale,
            String emailProfessionista
    ) {
        fotografoAmatorialeDAO.attivaNotifiche(
                emailAmatoriale,
                emailProfessionista
        );
    }


    // -----------------------------------------------------
    // 4. Conversazioni e messaggi
    // -----------------------------------------------------

    private void inizializzaConversazioni() {

        registraConversazione(
                "mario.rossi", "luca.verdi",
                LocalDateTime.of(2026, 12, 18, 10, 30),
                List.of(
                        new DatiMessaggio(true,
                                "Buongiorno Luca, vorrei chiederti un consiglio sulla fotografia di paesaggio. Come posso ottenere una maggiore nitidezza nelle mie foto?",
                                LocalDateTime.of(2026, 12, 18, 10, 35)),
                        new DatiMessaggio(false,
                                "Buongiorno Mario! Ti consiglio innanzitutto di utilizzare un treppiede e di prestare attenzione alla messa a fuoco. Anche la scelta del diaframma è importante.",
                                LocalDateTime.of(2026, 12, 18, 11, 10)),
                        new DatiMessaggio(true,
                                "Grazie per il consiglio! Proverò sicuramente a utilizzare un treppiede durante la mia prossima uscita fotografica.",
                                LocalDateTime.of(2026, 12, 18, 11, 25))
                )
        );

        registraConversazione(
                "mario.rossi", "giulia.neri",
                LocalDateTime.of(2026, 12, 19, 14, 15),
                List.of(
                        new DatiMessaggio(true,
                                "Ciao Giulia, sto iniziando a interessarmi alla street photography. Quali sono gli aspetti più importanti da considerare?",
                                LocalDateTime.of(2026, 12, 19, 14, 20)),
                        new DatiMessaggio(false,
                                "Ciao Mario! Ti suggerisco di concentrarti sulla composizione e sulla capacità di cogliere momenti spontanei. Cerca di osservare attentamente ciò che accade intorno a te.",
                                LocalDateTime.of(2026, 12, 19, 15, 0))
                )
        );

        registraConversazione(
                "anna.bianchi", "luca.verdi",
                LocalDateTime.of(2026, 12, 20, 9, 0),
                List.of(
                        new DatiMessaggio(true,
                                "Buongiorno, ho visto le tue fotografie naturalistiche e vorrei sapere come riesci a ottenere colori così equilibrati.",
                                LocalDateTime.of(2026, 12, 20, 9, 5)),
                        new DatiMessaggio(false,
                                "Buongiorno Anna! Cerco sempre di impostare correttamente il bilanciamento del bianco e di evitare un eccessivo intervento in post-produzione.",
                                LocalDateTime.of(2026, 12, 20, 9, 40)),
                        new DatiMessaggio(true,
                                "Capisco, grazie! Cercherò di prestare maggiore attenzione al bilanciamento del bianco.",
                                LocalDateTime.of(2026, 12, 20, 10, 0)),
                        new DatiMessaggio(true,
                                "Avrei anche un dubbio sulla scelta degli ISO quando fotografo in condizioni di scarsa illuminazione.",
                                LocalDateTime.of(2026, 12, 20, 10, 15))
                )
        );

        registraConversazione(
                "paolo.neri", "andrea.conti",
                LocalDateTime.of(2026, 12, 20, 16, 45),
                List.of(
                        new DatiMessaggio(true,
                                "Ciao Andrea, vorrei migliorare le mie fotografie di architettura. Come posso evitare le linee prospettiche troppo inclinate?",
                                LocalDateTime.of(2026, 12, 20, 16, 50)),
                        new DatiMessaggio(false,
                                "Ciao Paolo! Puoi utilizzare un obiettivo decentrabile oppure correggere la prospettiva in post-produzione. Cerca comunque di mantenere la fotocamera il più possibile in bolla.",
                                LocalDateTime.of(2026, 12, 20, 17, 30))
                )
        );

        registraConversazione(
                "francesca.galli", "sara.romano",
                LocalDateTime.of(2026, 12, 21, 11, 20),
                List.of(
                        new DatiMessaggio(true,
                                "Buongiorno Sara, mi piacerebbe iniziare a fotografare piccoli insetti. Quale attrezzatura mi consiglieresti?",
                                LocalDateTime.of(2026, 12, 21, 11, 25)),
                        new DatiMessaggio(false,
                                "Buongiorno Francesca! Per iniziare ti consiglierei un obiettivo macro e un buon sistema di illuminazione. Anche la stabilità della fotocamera è fondamentale.",
                                LocalDateTime.of(2026, 12, 21, 12, 0)),
                        new DatiMessaggio(true,
                                "Grazie mille! Inizierò a informarmi sugli obiettivi macro.",
                                LocalDateTime.of(2026, 12, 21, 12, 15))
                )
        );
    }

    private void registraConversazione(
            String usernameAmatoriale,
            String usernameProfessionista,
            LocalDateTime dataCreazione,
            List<DatiMessaggio> datiMessaggi
    ) {
        FotografoAmatoriale amatoriale = recuperaAmatoriale(usernameAmatoriale);
        FotografoProfessionista professionista = recuperaProfessionista(usernameProfessionista);

        DatiMessaggio primoDato = datiMessaggi.getFirst();

        Messaggio primoMessaggio = creaMessaggio(
                1,
                primoDato,
                amatoriale,
                professionista
        );

        Conversazione conversazione = new Conversazione(
                amatoriale,
                professionista,
                dataCreazione
        );

        conversazioneDAO.registraConPrimoMessaggio(
                conversazione,
                primoMessaggio
        );

        for (int i = 1; i < datiMessaggi.size(); i++) {
            Messaggio messaggio = creaMessaggio(
                    i + 1,
                    datiMessaggi.get(i),
                    amatoriale,
                    professionista
            );

            messaggioDAO.registra(messaggio, conversazione);
        }
    }

    private Messaggio creaMessaggio(
            int numeroMessaggio,
            DatiMessaggio dati,
            FotografoAmatoriale amatoriale,
            FotografoProfessionista professionista
    ) {
        UtenteRegistrato mittente;

        if (dati.mittenteAmatoriale()) {
            mittente = amatoriale;
        } else {
            mittente = professionista;
        }

        return new Messaggio(
                numeroMessaggio,
                mittente,
                dati.contenuto(),
                dati.dataInvio()
        );
    }

    private FotografoAmatoriale recuperaAmatoriale(String username) {
        Credenziali credenziali = credenzialiDAO.findByUsername(username);
        return fotografoAmatorialeDAO.findByCredentials(credenziali);
    }

    private FotografoProfessionista recuperaProfessionista(String username) {
        Credenziali credenziali = credenzialiDAO.findByUsername(username);
        return fotografoProfessionistaDAO.findByCredentials(credenziali);
    }

    private record DatiMessaggio(
            boolean mittenteAmatoriale,
            String contenuto,
            LocalDateTime dataInvio
    ) {}
}
