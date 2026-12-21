package controller.studiofotografia;

import bean.mailservice.EmailBean;
import boundary.EmailBoundary;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import exception.EmailSendingException;
import jakartamailservice.factory.EmailFactory;
import model.FotografoAmatoriale;
import model.FotografoProfessionista;

import java.util.Objects;

public class GestioneNotificheController {

    // Riferimento all'oggetto contenente le informazioni sulla sessione utente
    private final UserSessionContext userSessionContext;

    // riferimento alle istanze di classi DAO utilizzate dal Controller
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;

    private final EmailBoundary emailBoundary;

    // Riferimento al FotografoProfessionista di cui gestire le notifiche
    private final FotografoProfessionista fotografoSelezionato;


    public GestioneNotificheController(
            UserSessionContext userSessionContext,
            FotografoProfessionista fotografoSelezionato
    ) {
        this.userSessionContext = Objects.requireNonNull(userSessionContext);

        this.fotografoSelezionato = Objects.requireNonNull(fotografoSelezionato);

        this.fotografoAmatorialeDAO = ApplicationContext
                .getInstance()
                .getDAOFactory()
                .getFotografoAmatorialeDAO();

        this.emailBoundary = ApplicationContext
                .getInstance()
                .getEmailBoundary();
    }


    public boolean verificaStatoNotifiche() {

        FotografoAmatoriale profiloFotografoAmatoriale = recuperaFotografoAmatorialeAutenticato();

        // Verifica lo stato delle notifiche a GestioneNotificheController
        return profiloFotografoAmatoriale.haNotificheAttiveVerso(fotografoSelezionato.getEmail());
    }


    public void switchStatoNotifiche(){

        FotografoAmatoriale profiloFotografoAmatoriale = recuperaFotografoAmatorialeAutenticato();

        // 1 - Verifica se FotografoAmatoriale autenticato possiede notifiche attive verso fotografoSelezionato
        if (profiloFotografoAmatoriale
                .haNotificheAttiveVerso(
                        fotografoSelezionato.getEmail()
                )
        ) {
            // 2a - Disattiva le notifiche
            disattivaNotifiche(profiloFotografoAmatoriale);

        } else {
            // 2b - Attiva le notifiche
            attivaNotifiche(profiloFotografoAmatoriale);

        }
    }


    private void disattivaNotifiche(FotografoAmatoriale profiloFotografoAmatoriale) {

        // Aggiorna lo strato di persistenza
        fotografoAmatorialeDAO.disattivaNotifiche(
                profiloFotografoAmatoriale.getEmail(),
                fotografoSelezionato.getEmail()
        );

        // Aggiorna il Model
        profiloFotografoAmatoriale.disattivaNotificheVerso(
                fotografoSelezionato.getEmail()
        );

        try{
            // Invia email di conferma
            inviaEmailConfermaDisattivazioneNotifiche(profiloFotografoAmatoriale);

        } catch (EmailSendingException _) {
            // l'operazione è comunque conclusa con successo: l'eccezione viene ignorata
        }
    }


    private void attivaNotifiche(FotografoAmatoriale profiloFotografoAmatoriale) {

        // Aggiorna lo strato di persistenza
        fotografoAmatorialeDAO.attivaNotifiche(
                profiloFotografoAmatoriale.getEmail(),
                fotografoSelezionato.getEmail()
        );

        // Aggiorna il Model
        profiloFotografoAmatoriale.attivaNotificheVerso(
                fotografoSelezionato
        );

        try {
            // Invia email di conferma
            inviaEmailConfermaAttivazioneNotifiche(profiloFotografoAmatoriale);

        } catch (EmailSendingException _) {
            // l'operazione è comunque conclusa con successo: l'eccezione viene ignorata
        }
    }


    private FotografoAmatoriale recuperaFotografoAmatorialeAutenticato() {
        if (!(userSessionContext.getProfiloUtente() instanceof FotografoAmatoriale profiloFotografoAmatoriale)) {
            throw new IllegalArgumentException(
                    "Il profilo recuperato non è di tipo compatibile con l'operazione svolta."
            );
        }

        return profiloFotografoAmatoriale;
    }


    private void inviaEmailConfermaAttivazioneNotifiche(
            FotografoAmatoriale destinatario
    ) {
        EmailBean email = EmailFactory.getInstance().creaEmailConfermaAttivazioneNotifiche(
                destinatario.getEmail(),
                destinatario.getCredenziali().getUsername(),
                fotografoSelezionato.getCredenziali().getUsername()
        );

        emailBoundary.trasmettiEmail(email);
    }


    private void inviaEmailConfermaDisattivazioneNotifiche(
            FotografoAmatoriale destinatario
    ) {
        EmailBean email = EmailFactory.getInstance().creaEmailConfermaDisattivazioneNotifiche(
                destinatario.getEmail(),
                destinatario.getCredenziali().getUsername(),
                fotografoSelezionato.getCredenziali().getUsername()
        );

        emailBoundary.trasmettiEmail(email);
    }
}
