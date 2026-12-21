package controller.studiofotografia;

import bean.presentazione.FotografiaBean;
import bean.presentazione.ProfiloFotografoProfessionistaBean;

import java.util.List;

public interface StudioFotografiaFotografoAmatoriale {

    List<ProfiloFotografoProfessionistaBean> recuperaListaFotografiProfessionisti(int numeroPagina);

    List<FotografiaBean> recuperaFotografieFotografoSelezionato(ProfiloFotografoProfessionistaBean fotografoSelezionato);

    void iniziaGestioneNotifiche();

    boolean verificaStatoNotifiche();

    void switchStatoNotifiche();
}
