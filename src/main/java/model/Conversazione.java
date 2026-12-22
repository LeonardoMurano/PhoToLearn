package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Conversazione {

    private final FotografoAmatoriale mittente;
    private final FotografoProfessionista destinatario;
    private final LocalDateTime dataOrarioCreazione;

    private final List<Messaggio> messaggi;


    // Costruttore per una nuova conversazione.
    public Conversazione(
            FotografoAmatoriale mittente,
            FotografoProfessionista destinatario,
            LocalDateTime dataCreazione
    ) {
        this(
                mittente,
                destinatario,
                dataCreazione,
                new ArrayList<>()
        );
    }

    // Costruttore utilizzato durante la ricostruzione dalla persistenza.
    public Conversazione(
            FotografoAmatoriale mittente,
            FotografoProfessionista destinatario,
            LocalDateTime dataOrarioCreazione,
            List<Messaggio> messaggi
    ) {
        validaPartecipanti(
                mittente.getEmail(),
                destinatario.getEmail()
        );

        this.mittente = Objects.requireNonNull(mittente);
        this.destinatario = Objects.requireNonNull(destinatario);
        this.dataOrarioCreazione = Objects.requireNonNull(dataOrarioCreazione);
        this.messaggi = new ArrayList<>(Objects.requireNonNull(messaggi));

        validaMessaggi(messaggi);
    }


    private void validaPartecipanti(String emailMittente, String emailDestinatario) {
        if (emailMittente.equals(emailDestinatario)) {
            throw new IllegalArgumentException(
                    "I partecipanti alla conversazione devono essere distinti."
            );
        }
    }

    private void validaMessaggi(List<Messaggio> messaggi) {
        for (Messaggio messaggio : messaggi) {
            Objects.requireNonNull(messaggio);

            if (!partecipa(messaggio.getMittente())) {
                throw new IllegalArgumentException(
                        "Il mittente del messaggio non appartiene alla conversazione."
                );
            }
        }
    }


    private boolean partecipa(UtenteRegistrato utente) {
        String email = utente.getEmail();

        return mittente.getEmail().equals(email)
                || destinatario.getEmail().equals(email);
    }


    public void aggiungiMessaggio(Messaggio messaggio) {

        Objects.requireNonNull(messaggio);

        if (!partecipa(messaggio.getMittente())) {
            throw new IllegalArgumentException(
                    "Il mittente del messaggio non appartiene alla conversazione."
            );
        }

        messaggi.add(messaggio);
    }


    public FotografoAmatoriale getMittente() {
        return mittente;
    }

    public FotografoProfessionista getDestinatario() {
        return destinatario;
    }

    public LocalDateTime getDataOrarioCreazione() {
        return dataOrarioCreazione;
    }

    public List<Messaggio> getMessaggi() {
        return List.copyOf(messaggi);
    }
}