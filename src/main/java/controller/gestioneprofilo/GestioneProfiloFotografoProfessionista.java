package controller.gestioneprofilo;

import bean.ProfiloBean;
import bean.TematicheBean;

public interface GestioneProfiloFotografoProfessionista {

    ProfiloBean mostraInfoProfilo();

    void aggiornaProfilo(ProfiloBean modificheBean);

    TematicheBean TematicheToBean();
}
