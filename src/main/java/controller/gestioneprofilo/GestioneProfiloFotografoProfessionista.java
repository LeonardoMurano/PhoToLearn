package controller.gestioneprofilo;

import bean.presentazione.PathnameBean;
import bean.presentazione.ProfiloBean;
import bean.presentazione.TematicheBean;

public interface GestioneProfiloFotografoProfessionista {

    ProfiloBean mostraInfoProfilo();

    void aggiornaProfilo(ProfiloBean modificheBean);

    TematicheBean tematicheToBean();

    void iniziaGestioneFotografieProfilo();

    void caricaFotografia(PathnameBean pathnameBean);
}
