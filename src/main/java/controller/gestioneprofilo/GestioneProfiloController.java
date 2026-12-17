package controller.gestioneprofilo;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import bean.presentazione.*;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.fotografoamatoriale.FotografoAmatorialeDAO;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import model.*;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GestioneProfiloController implements GestioneProfiloFotografoAmatoriale, GestioneProfiloFotografoProfessionista {

    // riferimento all'oggetto contenente le informazioni sulla sessione utente
    private final UserSessionContext userSessionContext;

    // riferimento alle istanze di classi DAO utilizzate dal Controller
    private final FotografoAmatorialeDAO fotografoAmatorialeDAO;
    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;

    // riferimento al controller responsabile del coordinamento dello UC estensivo "Gestione Fotografie Profilo"
    private GestioneFotografieProfiloController gestioneFotografieProfiloController;


    // costruttore di GestioneProfiloController
    public GestioneProfiloController(
            UserSessionContext userSessionContext
    ) {
        this.userSessionContext = userSessionContext;

        this.fotografoAmatorialeDAO = ApplicationContext
                .getInstance()
                .getDAOFactory()
                .getFotografoAmatorialeDAO();

        this.fotografoProfessionistaDAO =  ApplicationContext
                .getInstance()
                .getDAOFactory()
                .getFotografoProfessionistaDAO();
    }


    @Override
    public ProfiloBean mostraInfoProfilo() {

        // recupera il profilo dell'utente autenticato
        UtenteRegistrato profilo = userSessionContext.getProfiloUtente();

        // costruisce un bean contenente le informazioni comuni a tutte le tipologie di utenti
        ProfiloBean profiloBean = new ProfiloBean(
                profilo.getCredenziali().getUsername(),
                profilo.getNome(),
                profilo.getCognome(),
                profilo.getDataNascita(),
                profilo.getEmail(),
                profilo.getCredenziali().getPassword()
        );

        // determina la tipologia di utente e costruisce il bean appropriato
        return switch (profilo) {

            case FotografoAmatoriale amatoriale -> profiloBean;

            case FotografoProfessionista professionista -> {
                // set<Tematica> viene convertito in set<String>
                yield new ProfiloFotografoProfessionistaBean(
                        profiloBean,
                        professionista.getDescrizioneProfilo(),
                        professionista.getTematiche()
                                .stream()
                                .map(Tematica::getDescrizione)
                                .collect(Collectors.toSet())
                );
            }

            default -> throw new IllegalStateException("Tipo di profilo utente non riconosciuto");
        };
    }


    @Override
    public void aggiornaProfilo(ProfiloBean modificheBean){

        // recupera il profilo dell'utente autenticato
        UtenteRegistrato profilo = userSessionContext.getProfiloUtente();

        /**Costruisce un nuovo oggetto UtenteRegistrato che rappresenta il profilo dell'utente aggiornato.
         * Nello switch, viene assegnato il riferimento contenuto in profilo
         * alla variabile amatoriale o professionista, in base al tipo concreto di istanza riferita.
         */
        UtenteRegistrato profiloAggiornato = switch (profilo) {
            case FotografoAmatoriale amatoriale ->
                    apportaModificheFotografoAmatoriale(modificheBean, amatoriale);

            case FotografoProfessionista professionista -> {
                // assegna il riferimento di modificheBean a variabile di tipo ProfiloFotografoProfessionistaBean
                if (!(modificheBean instanceof ProfiloFotografoProfessionistaBean modificheProBean)) {
                    throw new IllegalArgumentException(
                            "Bean non compatibile con il ruolo dell'utente."
                    );
                }

                yield apportaModificheFotografoProfessionista(modificheProBean, professionista);
            }

            default -> throw new IllegalStateException(
                    "Tipo di profilo utente non riconosciuto."
            );
        };

        // Sostituisce il riferimento al profilo dell'utente, in UserSessionContext, con quello del profilo aggiornato
        userSessionContext.setProfiloUtente(profiloAggiornato);
    }


    private FotografoAmatoriale apportaModificheFotografoAmatoriale(
            ProfiloBean modificheBean,
            FotografoAmatoriale amatoriale
    ){

        // costruisce oggetto FotografoAmatoriale contenente le modifiche apportate
        Credenziali credenzialiAggiornate = new Credenziali(
                amatoriale.getCredenziali().getUsername(),
                modificheBean.getPassword(),
                amatoriale.getCredenziali().getRuolo());
        FotografoAmatoriale profiloAggiornato = new FotografoAmatoriale(
                modificheBean.getNome(),
                modificheBean.getCognome(),
                amatoriale.getEmail(),
                modificheBean.getDataNascita(),
                credenzialiAggiornate,
                amatoriale.getListaFotProNotificheAttive()
        );

        // invoca metodo DAO per serializzare le modifiche apportate al profilo
        fotografoAmatorialeDAO.aggiorna(profiloAggiornato);

        return profiloAggiornato;
    }


    private FotografoProfessionista apportaModificheFotografoProfessionista(
            ProfiloFotografoProfessionistaBean modificheBean,
            FotografoProfessionista professionista
    ) {

        // mappa Set<String> contenente le descrizioni delle tematiche selezionate su Set<Tematica>
        Set<Tematica> modificheTematiche = tematicheFromDescrizioni(modificheBean.getTematiche());

        // costruisce oggetti necessari alla creazione di una nuova istanza di FotografoProfessionista
        Credenziali credenzialiAggiornate = new Credenziali(
                professionista.getCredenziali().getUsername(),
                modificheBean.getPassword(),
                professionista.getCredenziali().getRuolo()
        );
        InizializzazioneProfiloProfessionistaBean datiAggiornati = new InizializzazioneProfiloProfessionistaBean(
                modificheBean.getDescrizioneProfilo(),
                modificheTematiche,
                professionista.getFotografie()
        );

        // costruisce oggetto FotografoProfessionista contenente le modifiche apportate
        FotografoProfessionista profiloAggiornato = new FotografoProfessionista(
                modificheBean.getNome(),
                modificheBean.getCognome(),
                professionista.getEmail(),
                modificheBean.getDataNascita(),
                credenzialiAggiornate,
                datiAggiornati
        );

        // invoca metodo DAO per serializzare le modifiche apportate al profilo
        fotografoProfessionistaDAO.aggiorna(profiloAggiornato);

        return profiloAggiornato;
    }


    private Set<Tematica> tematicheFromDescrizioni(Set<String> descrizioni) {

        // Costruisce un Set<Tematica> contenente i valori dell'enum Tematica di cui sono contenute le descrizioni nel Set<String>
        Set<Tematica> tematiche = Arrays.stream(Tematica.values())
                .filter(tematica -> descrizioni.contains(tematica.getDescrizione()))
                .collect(Collectors.toSet());

        if (tematiche.size() != descrizioni.size()) {
            throw new IllegalArgumentException("Una o più tematiche non sono valide.");
        }

        return tematiche;
    }


    @Override
    public TematicheBean tematicheToBean(){

        // Costruisce un TematicheBean contenente la descrizione di ogni valore dell'enum Tematica
        return new TematicheBean(
                Arrays.stream(Tematica.values())
                        .map(Tematica::getDescrizione)
                        .collect(Collectors.toSet())
        );
    }


    @Override
    public void iniziaGestioneFotografieProfilo(){
        // invoca la creazione del controller applicativo con responsabilità
        // di coordinazione dello UC "Gestione Fotografie Profilo"
        gestioneFotografieProfiloController = userSessionContext.createGestioneFotografieProfiloController();
    }


    @Override
    public void caricaFotografia(PathnameBean pathnameBean){

        // delega il caricamento della fotografia a gestioneFotografieProfiloController
        gestioneFotografieProfiloController.caricaFotografia(pathnameBean);
    }


    @Override
    public FotografiaBean completaCaricamentoFotografia(InfoFacoltativeFotografiaBean infoFacoltativeFotografiaBean){

        // delega il completamento del caricamento della fotografia a gestioneFotografieProfiloController
        return gestioneFotografieProfiloController.completaCaricamentoFotografia(infoFacoltativeFotografiaBean);
    }


    @Override
    public FotografiaBean completaAggiornamentoFotografia(InfoFacoltativeFotografiaBean aggiornamentoFotografiaBean){

        // delega l'aggiornamento della fotografia a gestioneFotografieProfiloController
        return gestioneFotografieProfiloController.completaAggiornamentoFotografia(aggiornamentoFotografiaBean);
    }


    @Override
    public void eliminaFotografia(FotografiaBean eliminazioneFotografiaBean){

        // delega l'eliminazione della fotografia a gestioneFotografieProfiloController
        gestioneFotografieProfiloController.eliminaFotografia(eliminazioneFotografiaBean);
    }


    @Override
    public List<FotografiaBean> mostraListaFotografieProfilo(){

        // delega il recupero della lista di fotografie a gestioneFotografieProfiloController
        return gestioneFotografieProfiloController.mostraListaFotografieProfilo();
    }

}
