package controller.gestioneprofilo;

import bean.presentazione.*;

import java.util.List;

public interface GestioneProfiloFotografoProfessionista {

    ProfiloBean mostraInfoProfilo();

    void aggiornaProfilo(ProfiloBean modificheBean);

    TematicheBean tematicheToBean();

    void iniziaGestioneFotografieProfilo();

    void caricaFotografia(PathnameBean pathnameBean);

    FotografiaBean completaCaricamentoFotografia(InfoFacoltativeFotografiaBean infoFacoltativeFotografiaBean);

    FotografiaBean completaAggiornamentoFotografia(InfoFacoltativeFotografiaBean aggiornamentoFotografiaBean);

    void eliminaFotografia(FotografiaBean eliminazioneFotografiaBean);

    List<FotografiaBean> mostraListaFotografieProfilo();
}
