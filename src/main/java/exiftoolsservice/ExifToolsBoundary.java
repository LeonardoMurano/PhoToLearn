package exiftoolsservice;

import bean.presentazione.DatiExifBean;
import bean.presentazione.FileFotografiaBean;
import boundary.ExifBoundary;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import config.ConfigurationManager;
import exception.ExifToolsException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

public class ExifToolsBoundary implements ExifBoundary {

    // endpoint della comunicazione
    private final String endpoint;

    // API key per utilizzare il servizio ExifTools.com
    private final String apiKey;

    // oggetto che realizza la comunicazione HTTP
    private final HttpClient httpClient;

    // Deserializzatore JSON
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Componente responsabile della conversione della risposta JSON
    private final ExifToolsResponseMapper responseMapper = new ExifToolsResponseMapper();

    // Numero massimo di interrogazioni dello stato
    private static final int MAX_TENTATIVI = 15;

    // Intervallo tra le interrogazioni, espresso in millisecondi
    private static final long INTERVALLO_POLLING = 1000;


    // costruttore ExifToolsBoundary
    public ExifToolsBoundary() {

        this.apiKey = Objects.requireNonNull(
                ConfigurationManager
                        .getInstance()
                        .getExifToolsAPIKey()
        );

        this.endpoint = Objects.requireNonNull(
                ConfigurationManager
                        .getInstance()
                        .getExifToolsEndpoint()
        );

        this.httpClient = HttpClient.newHttpClient();
    }


    // Coordina l'estrazione dei metadati Exif
    @Override
    public DatiExifBean estraiDatiExif(FileFotografiaBean fotografiaBean) {

        // Verifica validità riferimento fotografiaBean
        Objects.requireNonNull(fotografiaBean);

        /** Generazione stringa delimitatore delle parti del corpo multipart:
         * ("--" + boundary) indica l'inizio di una nuova parte del corpo multipart;
         * ("--" + boundary + "--") indica la fine del corpo multipart.
         * Viene generata pseudocasualmente di modo che la sequenza
         * di separazione possa confondersi con il contenuto trasmesso.
         */
        String boundary = UUID.randomUUID().toString();

        // Costruisce il corpo multipart della richiesta HTTP
        byte[] corpoRichiesta = creaRichiestaMultipart(
                fotografiaBean.getContenuto(),
                fotografiaBean.getNome(),
                boundary
        );

        // Crea e invia la richiesta HTTP di estrazione dei metadati exif
        HttpResponse<String> risposta = inviaRichiesta(
                creaRichiestaPost(corpoRichiesta, boundary)
        );

        // Recupera il risultato dell'estrazione dei metadati exif,
        // restando in attesa se la risposta HTTP non è ancora completa
        JsonNode risultato = attendiCompletamento(risposta);

        // Restituisce il risultato, dopo averlo mappato in DatiExifBean
        return responseMapper.mappaDatiExif(risultato);
    }


    /**
     * Costruisce il corpo della richiesta multipart/form-data.
     * multipart consente di inviare più parti eterogenee nello stesso corpo HTTP:
     * nel nostro caso, il corpo è composto dal contenuto della fotografia.
     */
    private byte[] creaRichiestaMultipart(
            byte[] contenuto,
            String nomeFile,
            String boundary
    ) {

        // Creazione stream orientato alla scrittura di array di byte in memoria
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            /** Scrittura intestazione multipart
             * "\r\n" costituiscono il delimitatore di riga richiesto dal protocollo HTTP
             */
            scriviStringa(output, "--" + boundary + "\r\n");

            /** Scrittura intestazione della parte del corpo multipart successivo:
             * "Content-Disposition: form-data" indica che la parte appartiene a un campo di un modulo;
             * "name="file"" è il nome assegnato alla parte del corpo;
             * "filename=\""" è la variabile cui viene assegnato il valore caratteristico della parte del corpo.
             * A filename viene assegnato nomeFile.
             * I replacement servono a evitare che il nome del file inserito nell'intestazione HTTP,
             * venga interpretato come parte della sua struttura anziché come semplice valore.
             */
            scriviStringa(
                    output,
                    "Content-Disposition: form-data; name=\"file\"; filename=\""
                            + nomeFile.replace("\\", "_")
                            .replace("\"", "_")
                            .replace("\r", "")
                            .replace("\n", "")
                            + "\"\r\n"
            );

            // Indicazione del tipo di contenuto: dati binari generici
            scriviStringa(
                    output,
                    "Content-Type: application/octet-stream\r\n\r\n"
            );

            // Scrittura del contenuto in formato binario
            output.write(contenuto);

            // Conclusione del corpo multipart
            scriviStringa(output, "\r\n--" + boundary + "--\r\n");

            // Restituisce un byte[] contenente tutti i byte scritti sullo stream
            // ovvero, contenente l'intero corpo della richiesta HTTP
            return output.toByteArray();

        } catch (IOException ex) {
            throw new ExifToolsException(
                    "Impossibile costruire la richiesta multipart.",
                    ex
            );
        }
    }


    // Scrive una stringa sullo stream di output utilizzando UTF-8
    private void scriviStringa(
            ByteArrayOutputStream output,
            String valore
    ) throws IOException {

        output.write(valore.getBytes(StandardCharsets.UTF_8));
    }


    // Costruisce la richiesta HTTP POST (richiesta di elaborazione dei dati passati nel suo corpo)
    private HttpRequest creaRichiestaPost(byte[] corpoRichiesta, String boundary) {

        // Costruisce la richiesta POST (richiesta di elaborazione dei dati passati nel suo corpo)
        return HttpRequest.newBuilder()                      /* crea un builder di richieste HTTP */
                .uri(URI.create(endpoint))                   /* specifica dell'indirizzo da interrogare */
                .header("X-API-Key", apiKey)           /* inserimento API key necessarie ad autenticarsi */
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)    /* inserimento boundary utilizzato */
                .POST(HttpRequest.BodyPublishers.ofByteArray(corpoRichiesta))   /* specifica il tipo di richiesta POST e inserisce il corpo */
                .build();                                    /* costruisce l'oggetto HttpRequest definitivo */

    }

    // Invia una richiesta HTTP e restituisce la risposta
    private HttpResponse<String> inviaRichiesta(HttpRequest richiesta) {

        try {

            return httpClient.send(
                    richiesta,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

        } catch (IOException ex) {
            throw new ExifToolsException(
                    "Errore durante la comunicazione con ExifTools.com.",
                    ex
            );

        } catch (InterruptedException ex) {

            /** Se il thread su cui è eseguita un'operazione bloccante viene interrotto,
             * il suo flag isInterrupted viene settato.
             * send() è bloccante: nel caso in cui il thread viene interrotto solleva InterruptedException
             * (checked-exception) e resetta automaticamente il flag isInterrupted;
             * con interrupt() settiamo nuovamente tale flag, rendendo l'informazione disponibile
             * ai componenti che successivamente gestiscono l'eccezione sollevata.
             */
            Thread.currentThread().interrupt();

            throw new ExifToolsException(
                    "Comunicazione con ExifTools.com interrotta.",
                    ex
            );
        }
    }


    // Attende il completamento dell'estrazione EXIF
    private JsonNode attendiCompletamento(HttpResponse<String> risposta) {

        /** ExifTools.com, se non si verificano errori, può restituire risposte con i seguenti stati:
         * HTTP 200 OK + JSON status "completed":
         * estrazione terminata (la risposta contiene i metadati Exif estratti);
         *
         * HTTP 200 OK + JSON status "failed":
         * estrazione fallita (la risposta può contenere messaggio di errore);
         *
         * HTTP 202 Accepted + JSON status "processing":
         * elaborazione ancora in corso (la risposta contiene statusUrl).
         *
         * Nel terzo caso, è necessario interrogare statusUrl periodicamente fino al completamento dell'estrazione.
         * Una query a statusUrl, se non si verificano errori, può restituire:
         * HTTP 200 OK + JSON status "completed":
         * estrazione terminata (la risposta contiene i metadati Exif estratti);
         *
         * HTTP 200 OK + JSON status "failed":
         * estrazione fallita (la risposta può contenere messaggio di errore);
         *
         * HTTP 200 OK + JSON status "completed"||"pending"||"downloading":
         * elaborazione ancora in corso;
         */

        // Verifica che la richiesta POST iniziale sia stata accettata
        int statusCode = risposta.statusCode();

        if (statusCode != 200 && statusCode != 202) {
            throw new ExifToolsException(
                    "ExifTools.com ha restituito un errore HTTP: " + statusCode
            );
        }

        // Deserializza il corpo della risposta JSON iniziale, mappandola in JsonNode
        JsonNode risultato = deserializzaJson(risposta.body());

        // Recupera lo stato dell'elaborazione (Completed, Failed, Processing)
        String stato = risultato.path("status").asText();

        if (stato.isBlank()) {
            throw new ExifToolsException("La risposta di ExifTools.com non contiene uno stato valido.");
        }

        // Se l'elaborazione è terminata con successo, restituisce il risultato
        if ("completed".equals(stato)) {
            return risultato;
        }

        // Se l'elaborazione è fallita, solleva un'eccezione
        // inserendovi all'interno il valore del campo "message" recuperato dalla risposta, se esiste
        if ("failed".equals(stato)) {
            throw new ExifToolsException(
                    risultato
                            .path("message")                                          /* custom message */
                            .asText("Estrazione dei metadati EXIF non riuscita.")   /* default message */
            );
        }

        // Altrimenti, lo stato è "processing":

        // Recupera l'indirizzo da interrogare periodicamente fino al completamento dell'estrazione
        String statusUrl = risultato.path("statusUrl").asText(null);

        if (statusUrl == null || statusUrl.isBlank()) {
            throw new ExifToolsException(
                    "La risposta di ExifTools.com non contiene lo statusUrl."
            );
        }

        /** Un URI è un identificatore di una risorsa, rappresentato da una stringa strutturata in componenti:
         * schema, host, path, query.
         * Consente di implementare controlli di sicurezza per evitare di inviare
         * l'API key a un server diverso da quello previsto.
         */

        URI uriPolling = URI.create(statusUrl);
        URI uriEndpoint = URI.create(endpoint);

        /**Verifica se:
         * (1) uriPolling utilizza protocollo HTTPS (che garantisce comunicazione in rete sicura);
         * (2) verifica se uriPolling.getHost() && uriEndpoint.getHost() sono validi;
         * (3) uriPolling e uriEndpoint possiedono lo stesso host (ovvero, appartengono allo stesso server).
         */
        if (!"https".equalsIgnoreCase(uriPolling.getScheme())
                || uriPolling.getHost() == null
                || uriEndpoint.getHost() == null
                || !uriEndpoint.getHost().equalsIgnoreCase(uriPolling.getHost())) {
            throw new ExifToolsException(
                    "Indirizzo di polling non valido."
            );
        }

        // Delega l'esecuzione del polling al metodo dedicato
        return eseguiPolling(uriPolling);
    }


    // Interroga periodicamente ExifTools.com fino al completamento dell'elaborazione
    private JsonNode eseguiPolling(URI uriPolling) {

        for (int tentativo = 0; tentativo < MAX_TENTATIVI; tentativo++) {

            // Attende prima di effettuare una nuova interrogazione
            attendiIntervalloPolling();

            // Interroga il servizio e recupera la risposta JSON
            JsonNode risultato = interrogaStatoElaborazione(uriPolling);

            // Recupera lo stato aggiornato
            String stato = risultato.path("status").asText();

            if (stato.isBlank()) {
                throw new ExifToolsException(
                        "La risposta di ExifTools.com non contiene uno stato valido."
                );
            }

            // Se l'elaborazione è terminata con successo, restituisce il risultato
            if ("completed".equals(stato)) {
                return risultato;
            }

            // Se l'elaborazione è fallita, solleva un'eccezione
            // inserendovi all'interno il valore del campo "message" recuperato dalla risposta, se esiste
            if ("failed".equals(stato)) {
                throw new ExifToolsException(
                        risultato.path("message").asText(
                                "Estrazione dei metadati EXIF non riuscita."
                        )
                );
            }

            // Gli stati pending, downloading e processing indicano
            // che l'elaborazione non è ancora terminata.
            if (!"pending".equals(stato)
                    && !"downloading".equals(stato)
                    && !"processing".equals(stato)) {

                throw new ExifToolsException("Stato dell'elaborazione EXIF non riconosciuto: " + stato);
            }
        }

        // Se viene raggiunto il numero massimo di tentativi consentito, solleva un'eccezione
        throw new ExifToolsException("Tempo massimo di attesa per l'estrazione EXIF superato.");
    }


    // Attende l'intervallo previsto tra due interrogazioni
    private void attendiIntervalloPolling() {

        try {
            // Rimane bloccato per INTERVALLO_POLLING tempo
            Thread.sleep(INTERVALLO_POLLING);

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new ExifToolsException("Attesa del completamento dell'estrazione interrotta.", ex);
        }
    }


    // Interroga ExifTools.com per recuperare lo stato dell'elaborazione
    private JsonNode interrogaStatoElaborazione(URI uriPolling) {

        // Costruisce la richiesta GET (richiesta di informazioni sullo stato dell'elaborazione)
        HttpRequest richiestaPolling = HttpRequest.newBuilder()     /* crea un builder di richieste HTTP */
                .uri(uriPolling)                                    /* specifica dell'indirizzo da interrogare */
                .header("X-API-Key", apiKey)                  /* inserimento API key necessarie ad autenticarsi */
                .GET()                                              /* specifica il tipo di richiesta GET */
                .build();                                           /* costruisce l'oggetto HttpRequest definitivo */

        // Invia la richiesta GET e recupera la risposta
        HttpResponse<String> rispostaPolling = inviaRichiesta(richiestaPolling);

        // Verifica che la richiesta GET di polling sia stata accettata
        if (rispostaPolling.statusCode() != 200) {
            throw new ExifToolsException(
                    "Errore HTTP durante il controllo dell'elaborazione: "
                            + rispostaPolling.statusCode()
            );
        }

        // Deserializza la risposta JSON
        return deserializzaJson(rispostaPolling.body());
    }


    // Deserializza una stringa JSON in un JsonNode
    private JsonNode deserializzaJson(String json) {

        try {
            return objectMapper.readTree(json);

        } catch (IOException ex) {
            throw new ExifToolsException(
                    "Risposta JSON ricevuta da ExifTools.com non valida.",
                    ex
            );
        }
    }
}
