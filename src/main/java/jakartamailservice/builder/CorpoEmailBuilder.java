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

    public CorpoEmailBuilder aggiungiConclusione() {
        corpo.append("Se non hai richiesto quest'operazione, puoi ignorare questa email.");
        return this;
    }

    public String costruisci() {
        return corpo.toString();
    }
}
