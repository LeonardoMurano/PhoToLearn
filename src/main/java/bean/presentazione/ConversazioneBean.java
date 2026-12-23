package bean.presentazione;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ConversazioneBean {

    private final String usernameMittente;
    private final String usernameDestinatario;
    private final LocalDateTime dataOrarioCreazione;
    private final List<MessaggioBean> messaggi;
    private final boolean nuovoMessaggio;


    public ConversazioneBean(
            String usernameMittente,
            String usernameDestinatario,
            LocalDateTime dataOrarioCreazione,
            List<MessaggioBean> messaggi
    ) {
        this(usernameMittente, usernameDestinatario, dataOrarioCreazione, messaggi, false);
    }

    public ConversazioneBean(
            String usernameMittente,
            String usernameDestinatario,
            LocalDateTime dataOrarioCreazione,
            List<MessaggioBean> messaggi,
            boolean nuovoMessaggio
    ) {
        this.usernameMittente = Objects.requireNonNull(usernameMittente);
        this.usernameDestinatario = Objects.requireNonNull(usernameDestinatario);
        this.dataOrarioCreazione = Objects.requireNonNull(dataOrarioCreazione);
        this.messaggi = List.copyOf(Objects.requireNonNull(messaggi));
        this.nuovoMessaggio = nuovoMessaggio;
    }


    public String getUsernameMittente() {
        return usernameMittente;
    }

    public String getUsernameDestinatario() {
        return usernameDestinatario;
    }

    public LocalDateTime getDataOrarioCreazione() {
        return dataOrarioCreazione;
    }

    public List<MessaggioBean> getMessaggi() {
        return messaggi;
    }

    public boolean isNuovoMessaggio() {
        return nuovoMessaggio;
    }
}

