package boundary;

import bean.presentazione.FileBean;
import bean.presentazione.PathnameBean;

public interface FileSystemBoundary {

    /** Contratto di utilizzo del file system:
     *  consente di astrarre l'implementazione concreta delle interazioni con il file system.
     *  Da non confondere con il contratto di utilizzo del file system per rendere persistenti gli oggetti.
     */

    FileBean leggiContenutoFile(PathnameBean pathnameBean);

}
