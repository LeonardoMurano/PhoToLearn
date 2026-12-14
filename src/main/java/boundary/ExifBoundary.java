package boundary;

import bean.presentazione.DatiExifBean;
import bean.presentazione.FotografiaBean;

public interface ExifBoundary {

    DatiExifBean estraiDatiExif(FotografiaBean fotografiaBean);
}
