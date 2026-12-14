package config;

import exception.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**classe con responsabilità di:
 * 1-caricamento in memoria principale delle proprietà di configurazione del sistema
 * 2-mantenimento delle proprietà di configurazione del sistema
 * -----
 * la classe è singleton: le proprietà contenute in config.example.properties
 * sono condivise da tutte le classi del software.
 */
public class ConfigurationManager {

    //riferimento all'unica istanza di GestoreConfigurazione
    private static ConfigurationManager instance;

    private final Properties properties;


    // Costruttore privato: impedisce l'istanziazione esterna
    private ConfigurationManager() {
        properties = new Properties();
        caricaProperties();
    }

    // Getter dell'unica istanza di GestoreConfigurazione
    public static ConfigurationManager getInstance() {

        if (instance == null) {
            instance = new ConfigurationManager();
        }

        return instance;
    }


    //metodo con responsabilità di caricare tutte le proprietà definite in 'config.properties' all'interno di properties
    private void caricaProperties() {

        //blocco try-with-resources:
        // invoca close(.) dell'istanza di InputStream al termine del blocco try
        try(InputStream input = getClass().getResourceAsStream("/config.properties")) {

            //gestione caso in cui la risorsa non viene trovata
            if (input == null) {
                throw new ConfigurationException(
                        "Impossibile trovare config.properties nel classpath"
                );
            }

            //carica tutte le proprietà contenute in input, all'interno di properties
            properties.load(input);

        } catch (IOException ex) {
            throw new ConfigurationException(
                    "Errore durante la lettura di config.properties",
                    ex
            );
        }
    }

    //metodo con responsabilità di recuperare e validare una proprietà
    private String getProprieta(String nomeProprieta) {

        //recupera valore associato alla proprietà nomeProprieta
        String valore = properties.getProperty(nomeProprieta);

        //verifica se la proprietà nomeProprieta esiste e possiede valore significativo
        if (valore == null || valore.isBlank()) {
            throw new ConfigurationException(
                    "Proprietà '" + nomeProprieta + "' mancante o vuota"
            );
        }

        return valore.trim();
    }


    //getter della tipologia di GUI da utilizzare

    public TipologiaGUI getTipologiaGUI() {

        String valoreTipologiaGUI = getProprieta("TIPOLOGIA_GUI");

        //verifica se 'TIPOLOGIA_GUI' possiede un valore dell'enum TipologiaGUI
        try {
            return TipologiaGUI.valueOf(
                    valoreTipologiaGUI.toUpperCase()
            );

        } catch (IllegalArgumentException ex) {
            throw new ConfigurationException(
                    "Tipologia di GUI non riconosciuta: " + valoreTipologiaGUI,
                    ex
            );
        }
    }


    //getter della modalità di esecuzione da utilizzare

    public ModalitaEsecuzione getModalitaEsecuzione() {

        String valoreModalitaEsecuzione = getProprieta("MODALITA_ESECUZIONE");

        //verifica se 'MODALITA_ESECUZIONE' possiede un valore dell'enum ModalitaEsecuzione
        try {
            return ModalitaEsecuzione.valueOf(
                    valoreModalitaEsecuzione.toUpperCase()
            );

        } catch (IllegalArgumentException ex) {
            throw new ConfigurationException(
                    "Modalità di esecuzione non riconosciuta: " + valoreModalitaEsecuzione,
                    ex
            );
        }
    }

    public TipologiaPersistenzaFotografia getTipologiaPersistenzaFotografia() {

        String valoreTipologiaPersistenzaFotografie = getProprieta("TIPOLOGIA_PERSISTENZA_FOTOGRAFIA");

        try {
            return TipologiaPersistenzaFotografia.valueOf(
                    valoreTipologiaPersistenzaFotografie.toUpperCase()
            );

        } catch (IllegalArgumentException ex) {
            throw new ConfigurationException(
                    "Tipologia di persistenza delle fotografie non riconosciuta: " + valoreTipologiaPersistenzaFotografie,
                    ex
            );
        }
    }


    //getter proprietà del db

    public String getConnectionURL() {
        return getProprieta("CONNECTION_URL");
    }

    public String getDBUser() {
        return getProprieta("DB_USER");
    }

    public String getDBPassword() {
        return getProprieta("DB_PASS");
    }


    //getter proprietà utilizzate dal servizio esterno Jakarta Mail

    public String getMailSMTPHost() {
        return getProprieta("MAIL_SMTP_HOST");
    }

    public int getMailSMTPPort() {
        try {
            return Integer.parseInt(getProprieta("MAIL_SMTP_PORT"));
        } catch (NumberFormatException ex) {
            throw new ConfigurationException(
                    "Porta SMTP non valida",
                    ex
            );
        }
    }

    public String getMailSMTPUsername() {
        return getProprieta("MAIL_SMTP_USERNAME");
    }

    public String getMailSMTPPassword() {
        return getProprieta("MAIL_SMTP_PASSWORD");
    }


    // getter proprietà utilizzate dal servizio esterno ExifTools.com

    public String getExifToolsAPIKey() {
        return getProprieta("EXIFTOOLS_API_KEY");
    }

    public String getExifToolsEndpoint() {
        return getProprieta("EXIFTOOLS_ENDPOINT");
    }
}
