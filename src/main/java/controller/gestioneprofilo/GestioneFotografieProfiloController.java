package controller.gestioneprofilo;

import bean.presentazione.DatiExifBean;
import bean.presentazione.FileBean;
import bean.presentazione.FotografiaBean;
import bean.presentazione.PathnameBean;
import boundary.ExifBoundary;
import boundary.FileSystemBoundary;
import model.DatiExifFotografia;
import model.Fotografia;

import java.nio.file.Path;


public class GestioneFotografieProfiloController {

    // Riferimento alla boundary responsabile della gestione delle interazioni con il filesystem
    FileSystemBoundary fileSystemBoundary;
    // Riferimento alla boundary responsabile della gestione delle interazioni con il servizio ExifTools.com
    ExifBoundary exifBoundary;


    // costruttore GestioneFotografieProfiloController
    public GestioneFotografieProfiloController(
            FileSystemBoundary fileSystemBoundary,
            ExifBoundary exifBoundary
    ) {
        this.fileSystemBoundary = fileSystemBoundary;
        this.exifBoundary = exifBoundary;
    }


    // metodo che carica una fotografia dal filesystem, dato il suo pathname
    public Fotografia caricaFotografia(PathnameBean pathnameBean) {

        // invoca la lettura dei byte che compongono la fotografia dal filesystem
        FileBean fileBean = fileSystemBoundary.leggiContenutoFile(pathnameBean);

        // recupera il nome della fotografia
        Path path = Path.of(pathnameBean.getPathname());
        String nomeFile = path.getFileName().toString();

        // costruisce un'istanza di Fotografia
        Fotografia nuovaFotografia = new Fotografia(
                nomeFile,
                fileBean.getContenuto()
        );

        // costruisce oggetto FotografiaBean
        FotografiaBean fotografiaBean = new FotografiaBean(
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

        return null;
    }
}
