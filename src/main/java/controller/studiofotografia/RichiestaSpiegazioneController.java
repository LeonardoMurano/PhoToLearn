package controller.studiofotografia;

import bean.mailservice.EmailBean;
import bean.presentazione.ConversazioneBean;
import bean.presentazione.MessaggioBean;
import bean.presentazione.NuovoMessaggioBean;
import bean.presentazione.TipologiaProfiloBean;
import boundary.EmailBoundary;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.conversazione.ConversazioneDAO;
import dao.interfacce.messaggio.MessaggioDAO;
import jakartamailservice.factory.EmailFactory;
import model.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

public class RichiestaSpiegazioneController {

    // Riferimento all'oggetto contenente le informazioni sulla sessione utente
    private final UserSessionContext userSessionContext;

    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio di posta elettronica
    private final EmailBoundary emailBoundary;

    // Riferimento alle istanze di classi DAO utilizzate dal Controller
    private final ConversazioneDAO conversazioneDAO;
    private final MessaggioDAO messaggioDAO;

    // Riferimento alla conversazione su cui il controller opera
    private Conversazione conversazione;
    private boolean flagNuovaConversazione;


    public  RichiestaSpiegazioneController(
            UserSessionContext userSessionContext
    ) {
        this.userSessionContext = Objects.requireNonNull(userSessionContext);

        ApplicationContext applicationContext = ApplicationContext.getInstance();

        this.conversazioneDAO = applicationContext
                .getDAOFactory()
                .getConversazioneDAO();

        this.messaggioDAO = applicationContext
                .getDAOFactory()
                .getMessaggioDAO();

        this.emailBoundary = applicationContext.getEmailBoundary();

        this.flagNuovaConversazione = false;
    }


    public ConversazioneBean recuperaConversazione(FotografoProfessionista fotografoSelezionato) {

        Objects.requireNonNull(fotografoSelezionato);

        FotografoAmatoriale fotografoAmatoriale = recuperaFotografoAmatorialeAutenticato();

        // Recupera la conversazione tra il FotografoAmatoriale autenticato e il FotografoProfessionista selezionato
        conversazione =
                conversazioneDAO.findByPartecipanti(fotografoAmatoriale, fotografoSelezionato);

        // Restituisce ConversazioneBean, se esiste una Conversazione tra fotografoAmatoriale e fotografoSelezionato
        if(conversazione == null) {
            // Se non esiste, crea nuovo oggetto Conversazione senza alcun messaggio composto
            conversazione = creaNuovaConversazione(fotografoAmatoriale, fotografoSelezionato);
            flagNuovaConversazione = true;
        }

        // Restituisce il Bean contenente informazioni sulla conversazione
        return conversazioneToBean(conversazione);
    }


    private FotografoAmatoriale recuperaFotografoAmatorialeAutenticato() {
        if (!(userSessionContext.getProfiloUtente() instanceof FotografoAmatoriale profiloFotografoAmatoriale)) {
            throw new IllegalStateException(
                    "Il profilo recuperato non è di tipo compatibile con l'operazione svolta."
            );
        }

        return profiloFotografoAmatoriale;
    }


    private Conversazione creaNuovaConversazione(
            FotografoAmatoriale mittente,
            FotografoProfessionista destinatario
    ) {

        // Costruisce nuovo oggetto Conversazione
        return new Conversazione(
                mittente,
                destinatario,
                LocalDateTime.now(ZoneId.systemDefault())
        );
    }


    private ConversazioneBean conversazioneToBean(
            Conversazione conversazione
    ) {
        // 1 - Costruisce una lista di MessaggioBean
        List<MessaggioBean> messaggi = conversazione.getMessaggi()
                .stream()
                .map(this::messaggioToBean)
                .toList();

        // 2 - Costruisce un oggetto ConversazioneBean
        return new ConversazioneBean(
                conversazione.getMittente().getCredenziali().getUsername(),
                conversazione.getDestinatario().getCredenziali().getUsername(),
                conversazione.getDataOrarioCreazione(),
                messaggi
        );
    }


    private MessaggioBean messaggioToBean(Messaggio messaggio) {

        UtenteRegistrato mittente = messaggio.getMittente();

        TipologiaProfiloBean tipologiaMittente;

        // 1 - Determina il mittente del messaggio
        if (mittente instanceof FotografoAmatoriale) {
            tipologiaMittente = new TipologiaProfiloBean(
                    TipologiaProfiloBean.Tipologia.FOTOGRAFO_AMATORIALE
            );
        } else if (mittente instanceof FotografoProfessionista) {
            tipologiaMittente = new TipologiaProfiloBean(
                    TipologiaProfiloBean.Tipologia.FOTOGRAFO_PROFESSIONISTA
            );
        } else {
            throw new IllegalStateException(
                    "Tipologia di mittente non riconosciuta."
            );
        }

        // 2 - Costruisce MessaggioBean
        return new MessaggioBean(
                messaggio.getNumeroMessaggio(),
                mittente.getCredenziali().getUsername(),
                tipologiaMittente,
                messaggio.getContenuto(),
                messaggio.getDataOrarioInvio()
        );
    }


    public void aggiungiNuovaRichiesta(NuovoMessaggioBean nuovoMessaggioBean){

        FotografoAmatoriale mittente =
                recuperaFotografoAmatorialeAutenticato();

        // Costruisce un nuovo oggetto Messaggio
        Messaggio messaggio = new Messaggio(
                conversazione.getMessaggi().size() + 1,
                mittente,
                nuovoMessaggioBean.getContenuto(),
                LocalDateTime.now(ZoneId.systemDefault())
        );

        if (flagNuovaConversazione) {

            // Serializza il nuovo oggetto Conversazione, assieme al primo Messaggio che compone
            conversazioneDAO.registraConPrimoMessaggio(conversazione, messaggio);

        } else {

            // Serializza il nuovo oggetto Messaggio
            messaggioDAO.registra(messaggio, conversazione);

        }


        // Aggiunge il nuovo oggetto Messaggio alla Conversazione che lo compone
        conversazione.aggiungiMessaggio(messaggio);

        // Invia email di notifica al FotografoProfessionista destinatario del nuovo Messaggio
        inviaEmailNotificaNuovaRichiesta(conversazione.getDestinatario());
    }


    private void inviaEmailNotificaNuovaRichiesta(FotografoProfessionista fotografoProfessionista) {

        EmailBean email = EmailFactory.getInstance().creaEmailNotificaNuovaRichiesta(
                fotografoProfessionista.getEmail(),
                fotografoProfessionista.getCredenziali().getUsername()
        );

        emailBoundary.trasmettiEmail(email);
    }
}
