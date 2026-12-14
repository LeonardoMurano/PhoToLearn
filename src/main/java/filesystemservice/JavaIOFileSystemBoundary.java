package filesystemservice;

import bean.presentazione.FileBean;
import bean.presentazione.PathnameBean;
import boundary.FileSystemBoundary;
import exception.FotografiaException;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class JavaIOFileSystemBoundary implements FileSystemBoundary {


    // metodo che legge il contenuto binario di un file presente nel filesystem
    // e lo restituisce sotto forma di un array di byte
    @Override
    public FileBean leggiContenutoFile(PathnameBean pathnameBean) {

        // crea un oggetto che rappresenta il percorso pathname al filesystem
        File file = new File(pathnameBean.getPathname());

        // verifica che il percorso sia utilizzabile:
        // il file esiste, non è una directory e il processo ha i permessi in lettura su di esso
        if (!file.exists() || !file.isFile() || !file.canRead()) {
            throw new FotografiaException(
                    "Il file specificato non esiste o non è accessibile."
            );
        }

        // apertura stream di input bufferizzato orientato alla lettura di dati binari da file
        try (BufferedInputStream stream =
                     new BufferedInputStream(new FileInputStream(file))) {

            // legge tutti i byte presenti nello stream e li incapsula in FileBean
            return new FileBean(stream.readAllBytes());

        } catch (IOException ex) {
            throw new FotografiaException("Impossibile leggere il file specificato.", ex);
        }
    }
}
