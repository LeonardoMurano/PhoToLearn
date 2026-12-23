package ui.cli.incommoncli;

import ui.cli.AbstractCliView;
import ui.cli.CliView;
import ui.cli.fotografoamatorialecli.GestioneProfiloFotAmCliVIew;
import ui.cli.fotografoamatorialecli.PartecipazioneRadunoCliView;
import ui.cli.fotografoamatorialecli.StudioFotografiaFotAmCliView;
import ui.cli.fotografoprofessionistacli.GestioneProfiloFotProCliVIew;
import ui.cli.fotografoprofessionistacli.GestioneRaduniCliView;
import ui.cli.fotografoprofessionistacli.StudioFotografiaFotProCliView;

import java.util.List;

public class DashboardCliView extends AbstractCliView {

    @Override
    protected CliView render() {

        printer.printHeader("DASHBOARD");

        // recupera la tipologia di utente autenticato per decidere quale dashboard mostrare
        return switch (engine.getTipologiaProfilo().getTipologia()) {
            case FOTOGRAFO_AMATORIALE -> dashboardAmatoriale();
            case FOTOGRAFO_PROFESSIONISTA -> dashboardProfessionista();
        };
    }

    private CliView dashboardAmatoriale() {
        printer.printMenu(null, List.of(
                "Studia fotografia",
                "Gestisci profilo",
                "Esci"
        ));

        int scelta = reader.readInt("Scegli un'opzione: ", 1, 3);

        return switch (scelta) {
            case 1 -> new StudioFotografiaFotAmCliView();
            case 2 -> new GestioneProfiloFotAmCliVIew();
            case 3 -> null;
            default -> this;
        };
    }

    private CliView dashboardProfessionista() {
        printer.printMenu(null, List.of(
                "Gestisci richieste spiegazione",
                "Gestisci profilo",
                "Esci"
        ));

        int scelta = reader.readInt("Scegli un'opzione: ", 1, 3);

        return switch (scelta) {
            case 1 -> new StudioFotografiaFotProCliView();
            case 2 -> new GestioneProfiloFotProCliVIew();
            case 3 -> null;
            default -> this;
        };
    }
}
