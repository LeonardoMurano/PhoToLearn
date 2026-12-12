package bean.presentazione;

public class EmailBean {

    private final String mittente;
    private final String destinatario;
    private final String oggetto;
    private final String corpo;

    public EmailBean(String mittente, String destinatario,
                     String oggetto, String corpo) {

        this.mittente = mittente;
        this.destinatario = destinatario;
        this.oggetto = oggetto;
        this.corpo = corpo;
    }

    public String getMittente() {
        return mittente;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public String getOggetto() {
        return oggetto;
    }

    public String getCorpo() {
        return corpo;
    }
}
