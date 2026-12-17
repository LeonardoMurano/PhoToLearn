package controller.gestioneprofilo;

import bean.presentazione.*;
import boundary.ExifBoundary;
import boundary.FileSystemBoundary;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.fotografia.FotografiaDAO;
import exception.FotografiaException;
import imageoptimizationservice.ImageOptimizationService;
import model.DatiExifFotografia;
import model.Fotografia;
import model.FotografoProfessionista;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class GestioneFotografieProfiloController {

    // riferimento all'oggetto contenente le informazioni sulla sessione utente
    private final UserSessionContext userSessionContext;

    // Riferimento alla boundary responsabile della gestione delle interazioni con il filesystem
    private final FileSystemBoundary fileSystemBoundary;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio ExifTools.com
    private final ExifBoundary exifBoundary;
    // Riferimento al modulo responsabile dell'ottimizzazione delle immagini
    private final ImageOptimizationService imageOptimizationService;

    // Riferimento alle istanze di classi DAO utilizzate dal Controller
    private final FotografiaDAO fotografiaDAO;

    // Riferimento alla Model rappresentante la nuova fotografia
    private Fotografia nuovaFotografia;


    // costruttore GestioneFotografieProfiloController
    public GestioneFotografieProfiloController(
            UserSessionContext userSessionContext
    ) {
        this.userSessionContext = userSessionContext;

        this.fileSystemBoundary = ApplicationContext
                .getInstance()
                .getFileSystemBoundary();

        this.exifBoundary = ApplicationContext
                .getInstance()
                .getExifBoundary();

        this.fotografiaDAO = ApplicationContext
                .getInstance()
                .getDAOFactory()
                .getFotografiaDAO();

        this.imageOptimizationService = ApplicationContext
                .getInstance()
                .getImageOptimizationService();
    }


    // metodo che carica una fotografia dal filesystem e ne estrae i dati Exif, dato il suo pathname
    public void caricaFotografia(PathnameBean pathnameBean) {

        // verifica se l'utente può aggiungere nuove fotografie al proprio profilo
        verificaNumeroFotografie();

        // invoca la lettura dei byte che compongono la fotografia dal filesystem
        FileBean fileBean = fileSystemBoundary.leggiContenutoFile(pathnameBean);

        // invoca servizio per l'ottimizzazione dell'immagine
        byte[] contenutoOttimizzato = imageOptimizationService.ottimizza(fileBean.getContenuto());

        // recupera il nome della fotografia
        Path path = Path.of(pathnameBean.getPathname());
        String nomeFile = path.getFileName().toString();

        // costruisce un'istanza di Fotografia
        nuovaFotografia = new Fotografia(
                nomeFile,
                contenutoOttimizzato
        );

        // costruisce oggetto FotografiaBean
        FileFotografiaBean fotografiaBean = new FileFotografiaBean(
                fileBean,
                nomeFile
        );

        // invoca servizio esterno per l'estrazione dei metadati Exif della fotografia
        DatiExifBean datiExifBean = exifBoundary.estraiDatiExif(fotografiaBean);

        nuovaFotografia.setDatiExifFotografia(
                datiExifBean.getData(),
                datiExifBean.getOrario(),
                datiExifBean.getModelloFotocamera(),
                datiExifBean.getDiaframma(),
                datiExifBean.getTempoPosa(),
                datiExifBean.getIso()
        );
    }


    // Metodo che verifica se il FotografoProfessionista può aggiungere altre fotografie al proprio profilo
    public void verificaNumeroFotografie() {

        if (!(userSessionContext.getProfiloUtente() instanceof FotografoProfessionista profiloUtente)) {
            throw new IllegalStateException("L'utente autenticato non è un fotografo professionista.");
        }

        if(profiloUtente.haRaggiuntoNumeroMassimoFotografie()){
            throw new FotografiaException("Hai raggiunto il numero massimo di fotografie consentite.");
        }
    }


    // metodo che completa l'aggiunta di una nuova fotografia al profilo
    public FotografiaBean completaCaricamentoFotografia(InfoFacoltativeFotografiaBean infoFacoltativeFotografiaBean) {

        // setta gli attributi aggiuntivi della nuova Fotografia
        nuovaFotografia.setLuogoScatto(infoFacoltativeFotografiaBean.getLuogo());
        nuovaFotografia.setDescrizione(infoFacoltativeFotografiaBean.getDescrizioneFotografia());

        // serializza il nuovo oggetto Fotografia, associandolo al FotografoProfessionista autenticato
        if (!(userSessionContext.getProfiloUtente() instanceof FotografoProfessionista profiloUtente)) {
            throw new IllegalStateException("L'utente autenticato non è un fotografo professionista.");
        }
        fotografiaDAO.registra(nuovaFotografia, profiloUtente);

        // aggiunge la nuova fotografia alla lista di fotografie composte dal FotografoProfessionista autenticato
        profiloUtente.addFotografia(nuovaFotografia);

        // costruisce bean contenente le informazioni della nuova fotografia aggiunta al profilo
        return fotografiaToBean(
                nuovaFotografia,
                profiloUtente.getCredenziali().getUsername()
        );
    }


    public void eliminaFotografia(FotografiaBean eliminazioneFotografiaBean){

        Objects.requireNonNull(eliminazioneFotografiaBean);

        if (!(userSessionContext.getProfiloUtente() instanceof FotografoProfessionista fotografo)) {
            throw new IllegalStateException(
                    "L'operazione è disponibile soltanto per i fotografi professionisti."
            );
        }

        // Recupera il riferimento alla fotografia da eliminare
        Fotografia fotografiaDaEliminare = fotografo.getFotografie().get(eliminazioneFotografiaBean.getIndice());

        // Invoca metodo di FotografiaDAO responsabile dell'eliminazione della fotografia dallo strato di persistenza
        fotografiaDAO.elimina(fotografiaDaEliminare);

        // Rimuove il riferimento alla fotografiaDaEliminare dalla lista di fotografie composte da FotografoProfessionista
        fotografo.removeFotografia(eliminazioneFotografiaBean.getIndice());
    }


    public FotografiaBean completaAggiornamentoFotografia(InfoFacoltativeFotografiaBean aggiornamentoFotografiaBean) {

        Objects.requireNonNull(aggiornamentoFotografiaBean);

        if (!(userSessionContext.getProfiloUtente() instanceof FotografoProfessionista fotografo)) {
            throw new IllegalStateException(
                    "L'operazione è disponibile soltanto per i fotografi professionisti."
            );
        }

        int indice = aggiornamentoFotografiaBean.getIndice();
        if (indice < 0 || indice >= fotografo.getFotografie().size()) {
            throw new IllegalArgumentException(
                    "L'indice della fotografia selezionata non è valido."
            );
        }

        // Recupera riferimento alla fotografia cui sono state apportate le modifiche
        Fotografia fotografiaModificata = fotografo.getFotografie().get(indice);

        // Recupera le informazioni della fotografia aggiornate dal bean
        String nuovoLuogo = aggiornamentoFotografiaBean.getLuogo();
        String nuovaDescrizione =
                aggiornamentoFotografiaBean.getDescrizioneFotografia();

        // Verifica la validità dei valori aggiornati
        fotografiaModificata.validaLuogoScatto(nuovoLuogo);
        fotografiaModificata.validaDescrizione(nuovaDescrizione);

        // Aggiorna la fotografia nello strato di persistenza
        fotografiaDAO.aggiorna(
                fotografiaModificata,
                nuovoLuogo,
                nuovaDescrizione
        );

        // Aggiorna l'oggetto di Fotografia in memoria
        fotografiaModificata.setLuogoScatto(nuovoLuogo);
        fotografiaModificata.setDescrizione(nuovaDescrizione);

        // Costruisce bean contenente le informazioni della fotografia aggiornata
        return fotografiaToBean(
                fotografiaModificata,
                fotografo.getCredenziali().getUsername()
        );
    }


    // Metodo che coordina la costruzione di una lista di FotografiaBean
    public List<FotografiaBean> mostraListaFotografieProfilo(){

        if (!(userSessionContext.getProfiloUtente() instanceof FotografoProfessionista fotografo)) {
            throw new IllegalStateException(
                    "L'operazione è disponibile soltanto per i fotografi professionisti."
            );
        }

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
}
