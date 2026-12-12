package jakartamailservice;

import boundary.EmailBoundary;
import config.ConfigurationManager;
import exception.EmailSendingException;
import bean.presentazione.EmailBean;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class JakartaMailEmailBoundary  implements EmailBoundary {
    private final String mittente;
    private final Session session;


    //costruttore InvioEmailController
    public JakartaMailEmailBoundary() {

        //recupera l'unica istanza di ConfigurationManager
        ConfigurationManager configurationManager =
                ConfigurationManager.getInstance();

        //recupera credenziali account gmail utilizzato per l'invio delle email
        this.mittente = configurationManager.getMailSMTPUsername();
        String password = configurationManager.getMailSMTPPassword();   /* riferimento alla password è conservato in Authenticator */

        //configurazione proprietà del servizio Jakarta Mail
        Properties properties = new Properties();

        properties.put("mail.smtp.host",
                configurationManager.getMailSMTPHost());                    /* server a cui connettersi */
        properties.put("mail.smtp.port",
                String.valueOf(configurationManager.getMailSMTPPort()));    /* porta da utilizzare */
        properties.put("mail.smtp.auth", "true");                           /* comunica che il server richiede autenticazione del mittente */
        //STARTTLS trasforma la connessione non cifrata in connessione protetta mediante TLS
        properties.put("mail.smtp.starttls.enable", "true");                /* abilita il tentativo di utilizzare STARTTLS */
        properties.put("mail.smtp.starttls.required", "true");              /* rende obbligatorio STARTTLS */


        /** Configurazione della modalità di autenticazione:
         * Authenticator è una classe astratta di Jakarta.mail che consente di definire
         * come recuperare le credenziali necessarie per autenticarsi presso un server.
         * Per fare ciò, creiamo una classe anonima** che estende Authenticator
         * e ridefinisce il suo metodo protetto getPasswordAuthentication().
         * **classe anonima: classe che viene dichiarata e istanziata contemporaneamente, senza assegnarle un nome
         */
        Authenticator authenticator = new Authenticator() {

            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                //PasswordAuthentication è una classe di jakarta.mail che rappresenta una coppia di credenziali
                return new PasswordAuthentication(mittente, password);
            }
        };


        /** Creazione della Session Jakarta Mail, contenente:
         * - le proprietà di configurazione SMTP
         * - l'oggetto Authenticator che fornirà le credenziali
         */
        this.session = Session.getInstance(properties, authenticator);
    }


    // Metodo privato che si occupa della trasmissione effettiva.
    public void trasmettiEmail(EmailBean email) {

        try {

            /** creazione classe concreta di Jakarta Mail che rappresenta un messaggio di posta elettronica conforme al formato MIME:
             *  il parametro session serve ad associare il messaggio al contesto di configurazione dell'SMTP
             */

            MimeMessage messaggio = new MimeMessage(session);

            /** setting mittente:
             *  InternetAddress è una classe Jakarta Mail che rappresenta un indirizzo di posta elettronica nel formato previsto dallo standard
             */
            messaggio.setFrom(
                    new InternetAddress(email.getMittente())
            );

            /** setting destinatario:
             *  - Message.RecipientType è un enum di Jakarta Mail: TO == "Destinatario principale"
             *  - InternetAddress è una classe Jakarta Mail che rappresenta un indirizzo di posta elettronica nel formato previsto dallo standard
             */
            messaggio.setRecipient(
                    Message.RecipientType.TO,
                    new InternetAddress(email.getDestinatario())
            );

            /** setting dell'oggetto dell'email
             *  StandardCharsets.UTF_8.name() imposta la codifica UTF-8, restituita sotto forma di stringa (name())
             */
            messaggio.setSubject(
                    email.getOggetto(),
                    StandardCharsets.UTF_8.name()
            );

            /** setting del corpo dell'email
             *  StandardCharsets.UTF_8.name() imposta la codifica UTF-8, restituita sotto forma di stringa (name())
             */
            messaggio.setText(
                    email.getCorpo(),
                    StandardCharsets.UTF_8.name()
            );


            /** Trasmissione del messaggio tramite SMTP:
             * - Transport è una classe astratta di Jakarta Mail che rappresenta il meccanismo utilizzato per trasmettere i messaggi
             * - send(.) apre connessione verso SMTP e invia email
             */
            Transport.send(messaggio);

        } catch (MessagingException ex) {

            throw new EmailSendingException(
                    "Errore durante l'invio dell'email",
                    ex
            );
        }
    }
}
