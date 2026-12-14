package boundary;

import bean.presentazione.DatiExifBean;
import bean.presentazione.FileFotografiaBean;

public interface ExifBoundary {

    DatiExifBean estraiDatiExif(FileFotografiaBean fotografiaBean);
}
