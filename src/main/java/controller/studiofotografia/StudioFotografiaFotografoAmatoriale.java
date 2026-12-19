package controller.studiofotografia;

import bean.presentazione.ProfiloFotografoProfessionistaBean;

import java.util.List;

public interface StudioFotografiaFotografoAmatoriale {

    List<ProfiloFotografoProfessionistaBean> recuperaListaFotografiProfessionisti(int numeroPagina);
}
