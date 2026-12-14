package controller.gestioneprofilo;

import bean.presentazione.*;

public interface GestioneProfiloFotografoProfessionista {

    ProfiloBean mostraInfoProfilo();

    void aggiornaProfilo(ProfiloBean modificheBean);

    TematicheBean tematicheToBean();

    void iniziaGestioneFotografieProfilo();

    void caricaFotografia(PathnameBean pathnameBean);

    FotografiaBean completaCaricamentoFotografia(InfoFacoltativeFotografiaBean infoFacoltativeFotografiaBean);

    ListaFotografieBean mostraListaFotografieProfilo();
}
