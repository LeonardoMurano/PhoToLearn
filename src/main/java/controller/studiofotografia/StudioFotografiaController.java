package controller.studiofotografia;

import bean.presentazione.*;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StudioFotografiaController implements StudioFotografiaFotografoAmatoriale, StudioFotografiaFotografoProfessionista{

    // riferimento all'oggetto contenente le informazioni sulla sessione utente
    UserSessionContext userSessionContext;

    // riferimento alle istanze di classi DAO utilizzate dal Controller
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;

    // riferimento al controller responsabile del coordinamento dello UC estensivo "Gestione notifiche"
    private GestioneNotificheController gestioneNotificheController;

    // riferimento al controller responsabile del coordinamento dello UC estensivo "Richiesta spiegazione"
    private RichiestaSpiegazioneController richiestaSpiegazioneController;

    private FotografoProfessionista fotografoSelezionato;

    private static final int DIMENSIONE_PAGINA = 3;


    public StudioFotografiaController(
            UserSessionContext userSessionContext
    ){
        this.userSessionContext = userSessionContext;

        this.fotografoProfessionistaDAO = ApplicationContext
                .getInstance()
                .getDAOFactory()
                .getFotografoProfessionistaDAO();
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
}
