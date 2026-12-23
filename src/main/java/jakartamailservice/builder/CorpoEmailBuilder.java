package jakartamailservice.builder;

/** classe con responsabilità di costruzione del corpo delle email:
 * - viene applicato il pattern builder: ogni metodo concatena al corpo una nuova stringa e restituisce riferimento a StringBuilder stesso
 * - ciò consente di invocare più metodi concatenati sullo stesso oggetto StringBuilder
 * - la catena di chiamate deve terminare con costruisci() che trasforma l'oggetto StringBuilder in un oggetto String (immutabile)
 */
public class CorpoEmailBuilder {

    private final StringBuilder corpo;

    public CorpoEmailBuilder() {
        corpo = new StringBuilder();
    }

    public CorpoEmailBuilder aggiungiBenvenuto() {
        corpo.append("Benvenuto su PhoToLearn!\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiIntroduzione(String username) {
        corpo.append("Gentile ")
                .append(username)
                .append(",")
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiCodiceVerifica(String token) {
        corpo.append("Il tuo codice di verifica è: ")
                .append(token)
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiEsitoSuccesso(String operazione) {
        corpo.append("Operazione di ")
                .append(operazione)
                .append(" completata con successo!")
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiMessaggioNotifica(String username, String eventoNotificato){
        corpo.append("Ti informiamo che '")
                .append(username)
                .append("' ha appena ")
                .append(eventoNotificato)
                .append(".")
                .append("\n")
                .append("Accedi a PhoToLearn per visualizzare ulteriori informazioni.")
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiMessaggioNotifica(String eventoNotificato){
        corpo.append("Ti informiamo che è stato appena ")
                .append(eventoNotificato)
                .append(".")
                .append("\n")
                .append("Accedi a PhoToLearn per visualizzare ulteriori informazioni.")
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiMotivazioneEmail(String motivazione) {
        corpo.append("Hai ricevuto quest'email in quanto hai attivato le notifiche sulle novità riguardanti '")
                .append(motivazione)
                .append("'.")
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiInformazioniNotifiche(){
        corpo.append("E' possibile modificare quest'impostazione in qualsiasi momento dall'applicazione PhoToLearn.")
                .append("\n\n");
        return this;
    }

    public CorpoEmailBuilder aggiungiConclusione() {
        corpo.append("------------------")
                .append("\n")
                .append("Se non hai richiesto quest'operazione, puoi ignorare questa email.");
        return this;
    }

    public CorpoEmailBuilder aggiungiCustomText(String testo){
        corpo.append(testo)
                .append("\n\n");
        return this;
    }

    public String costruisci() {
        return corpo.toString();
    }
}
