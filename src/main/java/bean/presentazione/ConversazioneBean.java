package bean.presentazione;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ConversazioneBean {

    private final String usernameMittente;
    private final String usernameDestinatario;
    private final LocalDateTime dataCreazione;
    private final List<MessaggioBean> messaggi;


    public ConversazioneBean(
            String usernameMittente,
            String usernameDestinatario,
            LocalDateTime dataCreazione,
            List<MessaggioBean> messaggi
    ) {
        this.usernameMittente = Objects.requireNonNull(usernameMittente);
        this.usernameDestinatario = Objects.requireNonNull(usernameDestinatario);
        this.dataCreazione = Objects.requireNonNull(dataCreazione);
        this.messaggi = List.copyOf(Objects.requireNonNull(messaggi));
    }


    public String getUsernameMittente() {
        return usernameMittente;
    }

    public String getUsernameDestinatario() {
        return usernameDestinatario;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public List<MessaggioBean> getMessaggi() {
        return messaggi;
    }
}

