package ui.cli.fotografoamatorialecli;

import bean.presentazione.ProfiloFotografoProfessionistaBean;
import controller.studiofotografia.StudioFotografiaController;
import controller.studiofotografia.StudioFotografiaFotografoAmatoriale;
import ui.cli.AbstractCliView;
import ui.cli.CliView;

import java.util.List;

public class StudioFotografiaFotAmCliView extends AbstractCliView {

    StudioFotografiaFotografoAmatoriale studioFotografiaController;


    @Override
    protected CliView render(){

        // invoca metodo per la costruzione di StudioFotografiaController
        studioFotografiaController = engine.getSessionContext().createStudioFotografiaController();

        printer.printHeader("STUDIA FOTOGRAFIA");
        printer.printInfo(
                "Seleziona il fotografo professionista più adatto alle tue esigenze:\n"
                + "       - studia le sue fotografie e impara come sono state scattate;\n"
                + "       - scrivi richieste di chiarimento e per ricevere consigli.\n"
                + "       PhoToLearn - il tuo apprendimento inizia adesso!"
        );

        selezionaFotografoProfessionista(0);


        return null;
    }


    private void selezionaFotografoProfessionista(int numeroPagina){

        // Invoca metodo che restituisce una lista dei FotografiProfessionisti registrati al sistema
        List<ProfiloFotografoProfessionistaBean> listaFotografiProfessionisti =
                studioFotografiaController.recuperaListaFotografiProfessionisti(numeroPagina);
    }
}
