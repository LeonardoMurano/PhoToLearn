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
                "Partecipa a raduni fotografici",
                "Studia fotografia",
                "Gestisci profilo",
                "Esci"
        ));

        int scelta = reader.readInt("Scegli un'opzione: ", 1, 4);

        return switch (scelta) {
            case 1 -> new PartecipazioneRadunoCliView();
            case 2 -> new StudioFotografiaFotAmCliView();
            case 3 -> new GestioneProfiloFotAmCliVIew();
            case 4 -> null;
            default -> this;
        };
    }

    private CliView dashboardProfessionista() {
        printer.printMenu(null, List.of(
                "Gestisci i miei raduni fotografici",
                "Gestisci richieste spiegazione",
                "Gestisci profilo",
                "Esci"
        ));

        int scelta = reader.readInt("Scegli un'opzione: ", 1, 4);

        return switch (scelta) {
            case 1 -> new GestioneRaduniCliView();
            case 2 -> new StudioFotografiaFotProCliView();
            case 3 -> new GestioneProfiloFotProCliVIew();
            case 4 -> null;
            default -> this;
        };
    }
}
