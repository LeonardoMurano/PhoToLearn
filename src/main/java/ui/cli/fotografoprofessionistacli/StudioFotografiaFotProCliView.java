package ui.cli.fotografoprofessionistacli;

import bean.presentazione.ConversazioneBean;
import bean.presentazione.MessaggioBean;
import bean.presentazione.NuovoMessaggioBean;
import bean.presentazione.TipologiaProfiloBean;
import controller.studiofotografia.StudioFotografiaController;
import ui.cli.AbstractCliView;
import ui.cli.CliView;
import ui.cli.incommoncli.DashboardCliView;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StudioFotografiaFotProCliView extends AbstractCliView {

    private StudioFotografiaController studioFotografiaController;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private record SelezioneConversazione(
            ConversazioneBean conversazione,
            int indice
    ) {}

    @Override
    protected CliView render(){

        // invoca metodo per la costruzione di StudioFotografiaController
        studioFotografiaController = engine.getSessionContext().createStudioFotografiaController();

        printer.printHeader("INSEGNA FOTOGRAFIA");
        printer.printInfo("""
                 Nell'elenco a seguire, sono presenti tutte le conversazioni iniziate da parte di
                 fotografi amatoriali a cui partecipi: le conversazioni con richieste di messaggio
                 in sospeso sono messe in evidenza."""
        );

        try{

            Integer indiceConversazione = -1;

            // Invoca metodo per la selezione di una Conversazione
            SelezioneConversazione selezioneConversazione = selezionaConversazione();

            if(selezioneConversazione == null){
                return new DashboardCliView();
            }

            // Invoca metodo per la stampa a schermo dei dettagli della Conversazione selezionata
            mostraConversazione(selezioneConversazione.conversazione);

            // Invoca metodo per l'aggiunta di una nuova risposta alla Conversazione
            aggiungiRisposta(selezioneConversazione.indice);

        } catch (Exception ex) {
            //stampa a schermo messaggio di errore
            printer.printException("Errore nello studio di fotografia: ", ex);
            //restituisce DashboardCli
            return new DashboardCliView();
        }

        return new DashboardCliView();
    }


    private SelezioneConversazione selezionaConversazione() {

        // Invoca metodo che restituisce informazioni sulle conversazioni a cui è necessario rispondere
        List<ConversazioneBean> listaConversazioniBean =
                studioFotografiaController.caricaConversazioni();

        if (listaConversazioniBean.isEmpty()) {
            printer.printInfo("Non sono presenti conversazioni.");
            return null;
        }

        List<String> infoConversazioni = new ArrayList<>();
        for (ConversazioneBean conversazione : listaConversazioniBean) {

            String info =
                    conversazione.getUsernameMittente()
                            + " - "
                            + conversazione.getDataOrarioCreazione().format(DATE_TIME_FORMATTER);


            if (conversazione.isNuovoMessaggio()) {
                info += " - NUOVO MESSAGGIO";
            }

            infoConversazioni.add(info);
        }
        infoConversazioni.add("Annulla");

        // Consente all'utente di selezionare una delle conversazioni
        int scelta = mostraListaConversazioni(infoConversazioni);

        if (scelta == -1) {
            printer.printInfo("Ritorno alla dashboard.");
            return null;
        }

        // Determina la conversazione selezionata
        return new SelezioneConversazione(
                listaConversazioniBean.get(scelta),
                scelta
        );
    }


    private int mostraListaConversazioni(List<String> infoConversazioni) {

        printer.printMenu(
                "Conversazioni disponibili",
                infoConversazioni
        );

        int scelta = reader.readInt("Selezionare una conversazione: ", 1, infoConversazioni.size());

        if (scelta == infoConversazioni.size()) {
            return -1;
        }

        return scelta - 1;
    }


    private void mostraConversazione(ConversazioneBean conversazioneBean){


        // 1 - Stampa le informazioni inerenti la conversazione
        printer.printList(
                "INFORMAZIONI CONVERSAZIONE",
                List.of(
                        "Fotografo amatoriale: "
                                + conversazioneBean.getUsernameMittente(),

                        "Fotografo professionista: "
                                + conversazioneBean.getUsernameDestinatario(),

                        "Data creazione: "
                                + conversazioneBean.getDataOrarioCreazione().format(DATE_TIME_FORMATTER)
                )
        );

        List<MessaggioBean> messaggi = conversazioneBean.getMessaggi();

        if(messaggi.isEmpty()){
            printer.printInfo("La conversazione non contiene messaggi.");
            return;
        }

        // 2 - Stampa le informazioni inerenti i messaggi composti dalla conversazione
        printer.printSubheading("MESSAGGI");

        for (MessaggioBean messaggio : messaggi) {

            mostraMessaggio(conversazioneBean, messaggio);
        }

    }


    private void mostraMessaggio(
            ConversazioneBean conversazioneBean,
            MessaggioBean messaggioBean
    ){
        String mittente;

        if (messaggioBean.getTipologiaMittente().getTipologia()
                == TipologiaProfiloBean.Tipologia.FOTOGRAFO_PROFESSIONISTA) {

            mittente = "Tu";

        } else {
            mittente = conversazioneBean.getUsernameMittente();
        }

        String dataInvio = messaggioBean.getDataOrarioInvio().format(DATE_TIME_FORMATTER);

        printer.printMessage(
                mittente,
                dataInvio,
                messaggioBean.getContenuto()
        );
    }


    private void aggiungiRisposta(
            int indiceConversazione
    ){

        int scelta;
        String contenuto = "";

        do {
            contenuto = reader.readDescription(
                    "Il tuo messaggio",
                    "Inserire il contenuto del messaggio (max 250 caratteri):",
                    contenuto
            );

            printer.printMenu(
                    "Invio messaggio",
                    List.of("Conferma", "Modifica", "Annulla")
            );

            scelta = reader.readInt("Selezionare un'opzione: ", 1, 3);

        } while (scelta == 2);

        if (scelta == 3) {
            printer.printInfo("Operazione annullata.");
            return;
        }

        printer.printInfo("Invio risposta a richiesta di spiegazioni in corso...");

        // Invoca metodo per la costruzione del NuovoMessaggioBean
        costruisciNuovoMessaggioBean(contenuto, indiceConversazione);

        printer.printSuccess("Risposta a richiesta di chiarimento inviata con successo!");
    }


    private void costruisciNuovoMessaggioBean(
            String contenuto,
            int indiceConversazione
    ){

        NuovoMessaggioBean nuovoMessaggioBean = new NuovoMessaggioBean(
                contenuto,
                indiceConversazione
        );

        studioFotografiaController.aggiungiNuovaRisposta(nuovoMessaggioBean);
    }
}
