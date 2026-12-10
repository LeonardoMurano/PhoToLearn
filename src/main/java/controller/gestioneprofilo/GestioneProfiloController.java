package controller.gestioneprofilo;

import bean.ProfiloBean;
import bean.ProfiloFotografoProfessionistaBean;
import bean.TematicheBean;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.DAOFactory;
import model.*;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class GestioneProfiloController implements GestioneProfiloFotografoAmatoriale, GestioneProfiloFotografoProfessionista {

    // riferimento all'oggetto contenente le informazioni sulla sessione utente
    private final UserSessionContext userSessionContext;

    // riferimento all'oggetto contenente le informazioni sulla sessione dell'applicazione
    private final DAOFactory daoFactory;


    // costruttore di GestioneProfiloController
    public GestioneProfiloController(
            UserSessionContext userSessionContext
    ) {
        this.userSessionContext = userSessionContext;
        this.daoFactory = ApplicationContext.getInstance().getDAOFactory();
    }


    @Override
    public ProfiloBean mostraInfoProfilo() {

        // recupera il profilo dell'utente autenticato
        UtenteRegistrato profilo = userSessionContext.getProfiloUtente();

        // costruisce un bean, in funzione del tipo concreto di profilo
        return switch (profilo) {

            case FotografoAmatoriale amatoriale -> new ProfiloBean(
                    amatoriale.getCredenziali().getUsername(),
                    amatoriale.getNome(),
                    amatoriale.getCognome(),
                    amatoriale.getDataNascita(),
                    amatoriale.getEmail(),
                    amatoriale.getCredenziali().getPassword()
            );

            case FotografoProfessionista professionista ->
                // set<Tematica> viene convertito in set<String>
                    new ProfiloFotografoProfessionistaBean(
                            professionista.getCredenziali().getUsername(),
                            professionista.getNome(),
                            professionista.getCognome(),
                            professionista.getDataNascita(),
                            professionista.getEmail(),
                            professionista.getDescrizioneProfilo(),
                            professionista.getTematiche()
                                    .stream()
                                    .map(Tematica::getDescrizione)
                                    .collect(Collectors.toSet()),
                            professionista.getCredenziali().getPassword()
                    );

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
        FotografoAmatoriale profiloAggiornato = new FotografoAmatoriale(
                modificheBean.getNome(),
                modificheBean.getCognome(),
                amatoriale.getEmail(),
                modificheBean.getDataNascita(),
                amatoriale.getCredenziali().getUsername(),
                modificheBean.getPassword(),
                amatoriale.getCredenziali().getRuolo(),
                amatoriale.getListaFotProNotificheAttive()
        );

        // invoca metodo DAO per serializzare le modifiche apportate al profilo
        daoFactory.getFotografoAmatorialeDAO().aggiorna(profiloAggiornato);

        return profiloAggiornato;
    }


    private FotografoProfessionista apportaModificheFotografoProfessionista(
            ProfiloFotografoProfessionistaBean modificheBean,
            FotografoProfessionista professionista
    ) {

        // mappa Set<String> contenente le descrizioni delle tematiche selezionate su Set<Tematica>
        Set<Tematica> modificheTematiche = tematicheFromDescrizioni(modificheBean.getTematiche());

        // costruisce oggetto FotografoProfessionista contenente le modifiche apportate
        FotografoProfessionista profiloAggiornato = new FotografoProfessionista(
                modificheBean.getNome(),
                modificheBean.getCognome(),
                professionista.getEmail(),
                modificheBean.getDataNascita(),
                professionista.getCredenziali().getUsername(),
                modificheBean.getPassword(),
                professionista.getCredenziali().getRuolo(),
                modificheBean.getDescrizioneProfilo(),
                modificheTematiche,
                professionista.getFotografie()
        );

        // invoca metodo DAO per serializzare le modifiche apportate al profilo
        daoFactory.getFotografoProfessionistaDAO().aggiorna(profiloAggiornato);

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
    public TematicheBean TematicheToBean(){

        // Costruisce un TematicheBean contenente la descrizione di ogni valore dell'enum Tematica
        return new TematicheBean(
                Arrays.stream(Tematica.values())
                        .map(Tematica::getDescrizione)
                        .collect(Collectors.toSet())
        );
    }
}
