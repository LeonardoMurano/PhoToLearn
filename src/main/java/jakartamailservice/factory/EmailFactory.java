package jakartamailservice.factory;

import config.ConfigurationManager;
import jakartamailservice.builder.CorpoEmailBuilder;
import bean.mailservice.EmailBean;
import model.FotografoAmatoriale;

/** Classe con responsabilità di costruzione di nuovi oggetti Email:
 * applicazione del pattern singleton - può esistere al più una istanza di EmailFactory
 */
public class EmailFactory {

    private static EmailFactory instance;   /* riferimento all'unica istanza di EmailFactory */

    private final String mittente;

    //costruttore EmailFactory: private impedisce l'invocazione del costruttore da parte di oggetti di altre classi
    private EmailFactory() {
        ConfigurationManager configurationManager =
                ConfigurationManager.getInstance();

        this.mittente = configurationManager.getMailSMTPUsername();
    }

    //metodo che restituisce il riferimento all'unico oggetto di EmailFactory (se esiste, altrimenti lo crea)
    public static EmailFactory getInstance() {
        if (instance == null) {
            instance = new EmailFactory();
        }

        return instance;
    }


    public EmailBean creaEmailVerifica(String destinatario, String token) {

        String oggetto = "Verifica del tuo indirizzo email - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiBenvenuto()
                .aggiungiCodiceVerifica(token)
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }


    public EmailBean creaEmailConfermaRegistrazione(String destinatario) {

        String oggetto = "Registrazione completata con successo - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiBenvenuto()
                .aggiungiEsitoSuccesso("registrazione")
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }


    public EmailBean creaEmailConfermaAttivazioneNotifiche(
            String destinatario,
            String usernameDestinatario,
            String usernameFotografoPro
    ) {
        String oggetto = "Attivazione notifiche completata con successo - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiIntroduzione(usernameDestinatario)
                .aggiungiEsitoSuccesso("attivazione delle notifiche")
                .aggiungiCustomText(
                        "Da ora in avanti riceverà le notifiche per ogni nuova fotografia caricata da "
                                + usernameFotografoPro
                )
                .aggiungiInformazioniNotifiche()
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }


    public EmailBean creaEmailConfermaDisattivazioneNotifiche(
            String destinatario,
            String usernameDestinatario,
            String usernameFotografoPro
    ) {
        String oggetto = "Disattivazione notifiche completata con successo - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiIntroduzione(usernameDestinatario)
                .aggiungiEsitoSuccesso("disattivazione delle notifiche")
                .aggiungiCustomText(
                        "Non riceverà più notifiche per ogni nuova fotografia caricata da '"
                                + usernameFotografoPro
                                + "'."
                )
                .aggiungiInformazioniNotifiche()
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }


    public EmailBean creaEmailNotificaNuovaFotografia(
            String destinatario,
            String usernameDestinatario,
            String usernameFotografoPro
    ) {
        String oggetto = "E' stata aggiunta una nuova fotografia - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiIntroduzione(usernameDestinatario)
                .aggiungiMessaggioNotifica(
                        usernameFotografoPro,
                        "aggiunto una nuova fotografia"
                )
                .aggiungiMotivazioneEmail(usernameFotografoPro)
                .aggiungiInformazioniNotifiche()
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }


    public EmailBean creaEmailNotificaNuovaRichiesta(
            String destinatario,
            String usernameDestinatario
    ){
        String oggetto = "Esiste una nuova richiesta di chiarimenti da gestire - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiIntroduzione(usernameDestinatario)
                .aggiungiMessaggioNotifica(
                        "ricevuta una nuova richiesta di chiarimento"
                )
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }


    public EmailBean creaEmailNotificaNuovaRisposta(
            String destinatario,
            String usernameDestinatario
    ){
        String oggetto = "Hai ricevuto una nuova risposta ad una richiesta di chiarimento - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiIntroduzione(usernameDestinatario)
                .aggiungiMessaggioNotifica(
                        "ricevuta una risposta ad una tua richiesta di chiarimento"
                )
                .aggiungiConclusione()
                .costruisci();

        return new EmailBean(mittente, destinatario, oggetto, corpo);
    }
}
