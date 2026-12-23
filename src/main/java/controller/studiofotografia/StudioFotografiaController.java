package controller.studiofotografia;

import bean.mailservice.EmailBean;
import bean.presentazione.*;
import boundary.EmailBoundary;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.conversazione.ConversazioneDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import dao.interfacce.messaggio.MessaggioDAO;
import jakartamailservice.factory.EmailFactory;
import model.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class StudioFotografiaController implements StudioFotografiaFotografoAmatoriale, StudioFotografiaFotografoProfessionista{

    // riferimento all'oggetto contenente le informazioni sulla sessione utente
    UserSessionContext userSessionContext;

    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio di posta elettronica
    EmailBoundary emailBoundary;

    // riferimento alle istanze di classi DAO utilizzate dal Controller
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;
    private final ConversazioneDAO conversazioneDAO;
    private final MessaggioDAO messaggioDAO;

    // riferimento al controller responsabile del coordinamento dello UC estensivo "Gestione notifiche"
    private GestioneNotificheController gestioneNotificheController;

    // riferimento al controller responsabile del coordinamento dello UC estensivo "Richiesta spiegazione"
    private RichiestaSpiegazioneController richiestaSpiegazioneController;

    private FotografoProfessionista fotografoSelezionato;
    private List<Conversazione> listaConversazioni;

    private static final int DIMENSIONE_PAGINA = 3;


    public StudioFotografiaController(
            UserSessionContext userSessionContext
    ){
        this.userSessionContext = Objects.requireNonNull(userSessionContext);

        ApplicationContext applicationContext = ApplicationContext.getInstance();

        this.emailBoundary = applicationContext
                .getEmailBoundary();

        this.fotografoProfessionistaDAO = applicationContext
                .getDAOFactory()
                .getFotografoProfessionistaDAO();

        this.conversazioneDAO = applicationContext
                .getDAOFactory()
                .getConversazioneDAO();

        this.messaggioDAO = applicationContext
                .getDAOFactory()
                .getMessaggioDAO();
    }


    @Override
     public List<ProfiloFotografoProfessionistaBean> recuperaListaFotografiProfessionisti(
             int numeroPagina
    ){
        // Invoca metodo DAO per la deserializzazione di una pagina di oggetti FotografoProfessionista
        List<FotografoProfessionista> fotografi = fotografoProfessionistaDAO.findPagina(
                numeroPagina,
                DIMENSIONE_PAGINA
        );

        // Costruisce lista di ProfiloFotografoProfessionistaBean (1 per ogni FotografoProfessionista deserializzato)
        List<ProfiloFotografoProfessionistaBean> risultati = new ArrayList<>();
        for (FotografoProfessionista fotografo : fotografi) {
            risultati.add(fotografoProfessionistaToBean(fotografo));
        }

        // Restituisce la lista di ProfiloFotografoProfessionistaBean
        return risultati;
    }


    private ProfiloFotografoProfessionistaBean fotografoProfessionistaToBean(FotografoProfessionista fotografo){

        ProfiloBean infoGenericheBean = new ProfiloBean(
                fotografo.getCredenziali().getUsername(),
                fotografo.getNome(),
                fotografo.getCognome(),
                fotografo.getDataNascita(),
                fotografo.getEmail(),
                fotografo.getCredenziali().getPassword()
        );

        return new ProfiloFotografoProfessionistaBean(
                infoGenericheBean,
                fotografo.getDescrizioneProfilo(),
                fotografo.getTematiche()
                        .stream()
                        .map(Tematica::getDescrizione)
                        .collect(Collectors.toSet())
        );
    }


    @Override
    public List<FotografiaBean> recuperaFotografieFotografoSelezionato(
            ProfiloFotografoProfessionistaBean fotografoSelezionatoBean
    ){
        // Costruisce oggetto Credenziali del FotografoProfessionista di cui recuperare le informazioni
        Credenziali credenziali = new Credenziali(
                fotografoSelezionatoBean.getUsername(),
                fotografoSelezionatoBean.getRuolo()
                );

        // Invoca metodo per il recupero completo del FotografoProfessionista selezionato
        UtenteRegistrato fotografo = fotografoProfessionistaDAO.findByCredentials(credenziali);
        if (!(fotografo instanceof FotografoProfessionista fotografoProfessionista)) {
            throw new IllegalArgumentException(
                    "Il profilo recuperato non è di tipo compatibile con l'operazione svolta."
            );
        }

        this.fotografoSelezionato = fotografoProfessionista;


        // Invoca metodo per la costruzione di una lista di FotografiaBean
        return mostraListaFotografieProfilo(fotografoSelezionato);
    }


    // Metodo che coordina la costruzione di una lista di FotografiaBean
    private List<FotografiaBean> mostraListaFotografieProfilo(FotografoProfessionista fotografo){

        List<FotografiaBean> listaFotografieBean = new ArrayList<>();

        // for-each fotografia composta dal FotografoProfessionista
        // costruisce FotografiaBean e lo aggiunge a listaFotografieBean
        int index = 0;
        for(Fotografia fotografia : fotografo.getFotografie()){

            FotografiaBean fotografiaBean = fotografiaToBean(
                    fotografia,
                    fotografo.getCredenziali().getUsername()
            );

            fotografiaBean.setIndice(index);

            listaFotografieBean.add(fotografiaBean);
            index++;
        }

        return listaFotografieBean;
    }


    // Metodo responsabile della costruzione di un'istanza FotografiaBean
    private FotografiaBean fotografiaToBean(
            Fotografia fotografia,
            String usernameFotografo
    ) {

        // Recupera il riferimento all'istanza DatiExifFotografia composto da Fotografia
        DatiExifFotografia datiExif = fotografia.getDatiExifFotografia();
        if (datiExif == null) {
            throw new IllegalStateException(
                    "La fotografia non possiede un'istanza di DatiExifFotografia."
            );
        }

        DatiExifBean datiExifBean = new DatiExifBean(
                datiExif.getData(),
                datiExif.getOrario(),
                datiExif.getModelloFotocamera(),
                datiExif.getDiaframma(),
                datiExif.getTempoPosa(),
                datiExif.getIso()
        );

        return new FotografiaBean(
                datiExifBean,
                fotografia.getContenuto(),
                fotografia.getNome(),
                fotografia.getLuogoScatto(),
                fotografia.getDescrizioneFotografia(),
                usernameFotografo
        );
    }


    @Override
    public void iniziaGestioneNotifiche(){
        // Invoca la creazione del controller applicativo con responsabilità
        // di coordinazione dello UC "Gestione notifiche"
        gestioneNotificheController = userSessionContext.createGestioneNotificheController(fotografoSelezionato);
    }


    @Override
    public boolean verificaStatoNotifiche(){
        // Delega la verifica dello stato delle notifiche a GestioneNotificheController
        return gestioneNotificheController.verificaStatoNotifiche();
    }


    @Override
    public void switchStatoNotifiche(){
        // Delega la commutazione dello stato delle notifiche a GestioneNotificheController
        gestioneNotificheController.switchStatoNotifiche();
    }


    @Override
    public void iniziaRichiestaSpiegazione(){
        // Invoca la creazione del controller applicativo con responsabilità
        // di coordinazione dello UC "Richiesta Spiegazione"
        richiestaSpiegazioneController = userSessionContext.createRichiestaSpiegazioneController();
    }


    @Override
    public ConversazioneBean recuperaConversazione(){
        // Delega il recupero della conversazione a RichiestaSpiegazioneController
        return richiestaSpiegazioneController.recuperaConversazione(fotografoSelezionato);
    }


    @Override
    public void aggiungiNuovaRichiesta(NuovoMessaggioBean nuovoMessaggio){
        // Delega l'aggiunta del nuovo messaggio alla conversazione a RichiestaSpiegazioneController
        richiestaSpiegazioneController.aggiungiNuovaRichiesta(nuovoMessaggio);
    }


    public List<ConversazioneBean> caricaConversazioni(){

        // Associa riferimento al FotografoProfessionista autenticato all'attributo fotografoSelezionato
        fotografoSelezionato = recuperaFotografoProfessionistaAutenticato();

        // Invoca metodo che restituisce una lista di tutte le conversazioni esistenti
        // a cui partecipa FotografoProfessionista
        listaConversazioni =
                conversazioneDAO.findByFotografoProfessionista(fotografoSelezionato);

        // Costruisce lista di ConversazioneBean
        return listOfConversazioneToBean(listaConversazioni);
    }


    private List<ConversazioneBean> listOfConversazioneToBean(
        List<Conversazione> listaConversazioni
    ){
        // Costruisce lista di ConversazioneBean
        List<ConversazioneBean> listaConversazioniBean = new ArrayList<>();

        for (Conversazione conversazione : listaConversazioni) {

            listaConversazioniBean.add(conversazioneToBean(conversazione));
        }

        return listaConversazioniBean;
    }


    private ConversazioneBean conversazioneToBean(
            Conversazione conversazione
    ) {

        // 1 - Costruisce una lista di MessaggioBean
        List<MessaggioBean> messaggi = conversazione.getMessaggi()
                .stream()
                .map(this::messaggioToBean)
                .toList();


        // 2 - Verifica se l'ultimo messaggio è stato inviato da FotografoAmatoriale
        boolean nuovoMessaggio = false;

        if (conversazione.getMessaggi().getLast().getMittente() instanceof FotografoAmatoriale) {
            nuovoMessaggio = true;
        }

        // 3 - Costruisce un oggetto ConversazioneBean
        return new ConversazioneBean(
                conversazione.getMittente().getCredenziali().getUsername(),
                conversazione.getDestinatario().getCredenziali().getUsername(),
                conversazione.getDataOrarioCreazione(),
                messaggi,
                nuovoMessaggio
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


    private FotografoProfessionista recuperaFotografoProfessionistaAutenticato() {
        if (!(userSessionContext.getProfiloUtente() instanceof FotografoProfessionista profiloFotografoProfessionista)) {
            throw new IllegalStateException(
                    "Il profilo recuperato non è di tipo compatibile con l'operazione svolta."
            );
        }

        return profiloFotografoProfessionista;
    }


    public void aggiungiNuovaRisposta(NuovoMessaggioBean nuovoMessaggioBean){

        // Recupera il riferimento alla Conversazione selezionata
        int indice = nuovoMessaggioBean.getIndiceConversazione();

        if (indice < 0 || indice >= listaConversazioni.size()) {
            throw new IllegalArgumentException(
                    "Indice della conversazione non valido."
            );
        }

        Conversazione conversazioneSelezionata = listaConversazioni.get(indice);

        // Costruisce un nuovo oggetto Messaggio
        Messaggio messaggio = new Messaggio(
                conversazioneSelezionata
                        .getMessaggi()
                        .size() + 1,
                fotografoSelezionato,
                nuovoMessaggioBean.getContenuto(),
                LocalDateTime.now(ZoneId.systemDefault())
        );

        // Serializza il nuovo oggetto Messaggio
        messaggioDAO.registra(messaggio, conversazioneSelezionata);

        // Aggiunge il nuovo oggetto Messaggio alla Conversazione che lo compone
        conversazioneSelezionata.aggiungiMessaggio(messaggio);

        // Invia email di notifica al FotografoAmatoriale destinatario del nuovo Messaggio
        inviaEmailNotificaNuovaRisposta(conversazioneSelezionata.getMittente());
    }


    private void inviaEmailNotificaNuovaRisposta(FotografoAmatoriale fotografoAmatoriale) {

        EmailBean email = EmailFactory.getInstance().creaEmailNotificaNuovaRisposta(
                fotografoAmatoriale.getEmail(),
                fotografoAmatoriale.getCredenziali().getUsername()
        );

        emailBoundary.trasmettiEmail(email);
    }
}
