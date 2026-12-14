package controller.gestioneprofilo;

import bean.presentazione.*;
import boundary.ExifBoundary;
import boundary.FileSystemBoundary;
import context.ApplicationContext;
import context.UserSessionContext;
import dao.interfacce.fotografia.FotografiaDAO;
import model.DatiExifFotografia;
import model.Fotografia;
import model.FotografoProfessionista;

import java.nio.file.Path;


public class GestioneFotografieProfiloController {

    // riferimento all'oggetto contenente le informazioni sulla sessione utente
    private final UserSessionContext userSessionContext;

    // Riferimento alla boundary responsabile della gestione delle interazioni con il filesystem
    private final FileSystemBoundary fileSystemBoundary;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio ExifTools.com
    private final ExifBoundary exifBoundary;

    // Riferimento alle istanze di classi DAO utilizzate dal Controller
    private final FotografiaDAO fotografiaDAO;

    // Riferimento alla Model rappresentante la nuova fotografia
    Fotografia nuovaFotografia;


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
    }


    // metodo che carica una fotografia dal filesystem e ne estrae i dati Exif, dato il suo pathname
    public void caricaFotografia(PathnameBean pathnameBean) {

        // invoca la lettura dei byte che compongono la fotografia dal filesystem
        FileBean fileBean = fileSystemBoundary.leggiContenutoFile(pathnameBean);

        // recupera il nome della fotografia
        Path path = Path.of(pathnameBean.getPathname());
        String nomeFile = path.getFileName().toString();

        // costruisce un'istanza di Fotografia
        nuovaFotografia = new Fotografia(
                nomeFile,
                fileBean.getContenuto()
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
        DatiExifFotografia datiExifNuovaFotografia = nuovaFotografia.getDatiExifFotografia();
        DatiExifBean datiExifBean = new DatiExifBean(
                datiExifNuovaFotografia.getData(),
                datiExifNuovaFotografia.getOrario(),
                datiExifNuovaFotografia.getModelloFotocamera(),
                datiExifNuovaFotografia.getDiaframma(),
                datiExifNuovaFotografia.getTempoPosa(),
                datiExifNuovaFotografia.getIso()
        );
        return new FotografiaBean(
                datiExifBean,
                nuovaFotografia.getContenuto(),
                nuovaFotografia.getNome(),
                nuovaFotografia.getLuogoScatto(),
                nuovaFotografia.getDescrizioneFotografia(),
                profiloUtente.getCredenziali().getUsername()
        );
    }
}
