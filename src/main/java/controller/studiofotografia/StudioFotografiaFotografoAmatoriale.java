package controller.studiofotografia;

import bean.presentazione.ConversazioneBean;
import bean.presentazione.FotografiaBean;
import bean.presentazione.NuovoMessaggioBean;
import bean.presentazione.ProfiloFotografoProfessionistaBean;
import model.Conversazione;
import model.FotografoProfessionista;

import java.util.List;

public interface StudioFotografiaFotografoAmatoriale {

    List<ProfiloFotografoProfessionistaBean> recuperaListaFotografiProfessionisti(int numeroPagina);

    List<FotografiaBean> recuperaFotografieFotografoSelezionato(ProfiloFotografoProfessionistaBean fotografoSelezionato);

    void iniziaGestioneNotifiche();

    boolean verificaStatoNotifiche();

    void switchStatoNotifiche();

    void iniziaRichiestaSpiegazione();

    ConversazioneBean recuperaConversazione();

    void aggiungiNuovaRichiesta(NuovoMessaggioBean nuovoMessaggio);
}
