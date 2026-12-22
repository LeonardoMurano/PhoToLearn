package ui.cli.fotografoamatorialecli;

import bean.presentazione.*;
import controller.studiofotografia.StudioFotografiaFotografoAmatoriale;
import exception.InvalidInputException;
import ui.cli.AbstractCliView;
import ui.cli.CliView;
import ui.cli.incommoncli.DashboardCliView;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class StudioFotografiaFotAmCliView extends AbstractCliView {

    private StudioFotografiaFotografoAmatoriale studioFotografiaController;

    private record NavigazionePagina(
            int numeroPagina,
            List<ProfiloFotografoProfessionistaBean> fotografi
    ) {}

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");


    @Override
    protected CliView render(){

        // invoca metodo per la costruzione di StudioFotografiaController
        studioFotografiaController = engine.getSessionContext().createStudioFotografiaController();

        printer.printHeader("STUDIA FOTOGRAFIA");
        printer.printInfo("""
                Seleziona il fotografo professionista più adatto alle tue esigenze:
                       - studia le sue fotografie e impara come sono state scattate;
                       - scrivi richieste di chiarimento e chiedi consigli;
                       - attiva le notifiche per restare aggiornato su tutte le nuove fotografie aggiunte al profilo."""
        );

        try {
            // Invoca metodo per la selezione di un FotografoProfessionista
            ProfiloFotografoProfessionistaBean fotografoSelezionatoBean = selezionaFotografoProfessionista();

            if (fotografoSelezionatoBean == null) {
                return new DashboardCliView();
            }

            // Invoca metodo per recuperare il profilo completo del FotografoProfessionista selezionato
            List<FotografiaBean> listaFotografieBean = recuperaProfiloFotografoSelezionato(fotografoSelezionatoBean);

            while (true) {

                // Invoca metodo di presentazione del profilo completo del FotografoProfessionista selezionato
                mostraProfiloFotografoProfessionista(fotografoSelezionatoBean);

                // Meccanismo di scelta per determinare quale operazione svolgere
                printer.printMenu(
                        "Opzioni disponibili",
                        List.of("Visualizza fotografie",
                                "Scrivi messaggio",
                                "Gestisci notifiche",
                                "Torna alla dashboard"
                        )
                );

                int scelta = reader.readInt("Selezionare un'opzione: ", 1, 4);

                switch (scelta) {
                    case 1 -> visualizzaFotografie(listaFotografieBean);
                    case 2 -> richiediSpiegazioni(fotografoSelezionatoBean);
                    case 3 -> gestisciNotifiche(fotografoSelezionatoBean);
                    case 4 -> {
                        return new DashboardCliView();
                    }
                    default -> throw new InvalidInputException("Opzione selezionata non valida.");
                }
            }
        } catch (Exception ex) {
            //stampa a schermo messaggio di errore
            printer.printException("Errore nella gestione del profilo: ", ex);
            //restituisce DashboardCli
            return new DashboardCliView();
        }
    }


    private ProfiloFotografoProfessionistaBean selezionaFotografoProfessionista(){

        int numeroPagina = 0;
        boolean navigazioneAttiva = true;


        // 1 - Invoca metodo che restituisce la prima pagina di FotografiProfessionisti
        List<ProfiloFotografoProfessionistaBean> listaFotografiProfessionisti =
                studioFotografiaController.recuperaListaFotografiProfessionisti(numeroPagina);

        // Gestione del caso in cui non sono presenti fotografi professionisti
        if (listaFotografiProfessionisti.isEmpty()) {
            throw new IllegalStateException("Non sono presenti fotografi professionisti.");
        }

        while(navigazioneAttiva) {

            // 2 - Costruisce le opzioni del menù

            List<String> options = costruisciOpzioniMenu(
                    listaFotografiProfessionisti,
                    numeroPagina
            );

            // Stampa il menù contenente options
            printer.printMenu("Selezionare un fotografo professionista", options);


            // 3 - Meccanismo di scelta

            // Acquisizione input da parte dell'utente
            int scelta = reader.readInt(
                    "Scelta: ",
                    1,
                    options.size()
            );

            int numeroFotografi = listaFotografiProfessionisti.size();


            if (scelta <= numeroFotografi) {

                // Se viene selezionato un FotografoProfessionista, restituisce il bean corrispondente
                return listaFotografiProfessionisti.get(scelta - 1);

            } else if (scelta == numeroFotografi + 1
                    || (numeroPagina > 0 && scelta == numeroFotografi + 2)) {

                // Determina se è necessario andare alla pagina successiva o precedente
                boolean paginaSuccessiva;
                if(scelta == numeroFotografi + 1){
                    paginaSuccessiva = true;
                } else {
                    paginaSuccessiva = false;
                }

                // Invoca metodo per il cambio di pagina
                NavigazionePagina navigazione = cambiaPagina(
                        numeroPagina,
                        listaFotografiProfessionisti,
                        paginaSuccessiva
                );

                // Estrae dal record navigazione gli attributi inerenti la nuova pagina caricata
                numeroPagina = navigazione.numeroPagina();
                listaFotografiProfessionisti = navigazione.fotografi();

            } else {

                // Annulla la selezione
                navigazioneAttiva = false;
            }
        }

        printer.printInfo("Selezione fotografo professionista annullata.");

        return null;
    }


    private List<String> costruisciOpzioniMenu(
            List<ProfiloFotografoProfessionistaBean> fotografi,
            int numeroPagina
    ) {

        List<String> options = new ArrayList<>();

        // Aggiunge un'opzione per ogni fotografo professionista
        for (ProfiloFotografoProfessionistaBean fotografo : fotografi) {

            String tematiche = String.join(", ", fotografo.getTematiche());

            String descrizione = fotografo.getUsername()
                    + " - Tematiche: "
                    + (tematiche.isEmpty() ? "Nessuna" : tematiche);

            options.add(descrizione);
        }

        // Aggiunge le opzioni di navigazione
        options.add("Pagina successiva");

        if (numeroPagina > 0) {
            options.add("Pagina precedente");
        }

        options.add("Annulla");

        return options;
    }


    private NavigazionePagina cambiaPagina(
            int numeroPagina,
            List<ProfiloFotografoProfessionistaBean> fotografiCorrenti,
            boolean paginaSuccessiva
    ) {

        // Determina il numero della nuova pagina
        int nuovaPagina;
        if(paginaSuccessiva) {
            nuovaPagina = numeroPagina + 1;
        } else {
            nuovaPagina = numeroPagina - 1;
        }

        // Invoca metodo per il caricamento della nuova pagina di FotografoProfessionista
        List<ProfiloFotografoProfessionistaBean> fotografi =
                studioFotografiaController.recuperaListaFotografiProfessionisti(
                        nuovaPagina
                );

        // Gestione del caso in cui la nuova pagina restituita è vuota
        if (fotografi.isEmpty()) {

            // Se una pagina successiva è vuota allora si è arrivati all'ultima pagina
            if (paginaSuccessiva) {
                printer.printInfo("Non ci sono altre pagine.");

                // Restituisce l'ultima pagina caricata
                return new NavigazionePagina(
                        numeroPagina,
                        fotografiCorrenti
                );
            }

            // Se una pagina precedente è vuota solleva eccezione
            throw new IllegalStateException(
                    "Impossibile recuperare la pagina precedente."
            );
        }

        // Restituisce nuova istanza di un record, contenente le informazioni della nuova pagina
        return new NavigazionePagina(nuovaPagina, fotografi);
    }


    private List<FotografiaBean> recuperaProfiloFotografoSelezionato(
            ProfiloFotografoProfessionistaBean fotografoSelezionato
    ){
        return studioFotografiaController.recuperaFotografieFotografoSelezionato(fotografoSelezionato);
    }


    private void mostraProfiloFotografoProfessionista(
            ProfiloFotografoProfessionistaBean fotografoProfessionista
    ) {
        printer.printHeader("INFO PROFILO");
        printer.printList(
                null,
                List.of("username: " + fotografoProfessionista.getUsername(),
                        "nome: " + fotografoProfessionista.getNome(),
                        "cognome: " + fotografoProfessionista.getCognome(),
                        "data di nascita: " + fotografoProfessionista.getDataNascita().format(DATE_FORMATTER),
                        "email: " + fotografoProfessionista.getEmail(),
                        "tematiche: " + String.join(", ", fotografoProfessionista.getTematiche())
                )
        );
        printer.printDescription("descrizione profilo", fotografoProfessionista.getDescrizioneProfilo());
    }


    private void visualizzaFotografie(List<FotografiaBean> listaFotografieBean){

        // Invoca metodo di selezione della fotografia da visualizzare
        FotografiaBean fotografiaSelezionata = selezionaFotografia(listaFotografieBean);

        if(fotografiaSelezionata == null){
            return;
        }

        // Invoca metodo di presentazione della fotografia selezionata
        mostraFotografia(fotografiaSelezionata);
    }


    private FotografiaBean selezionaFotografia(
            List<FotografiaBean> listaFotografie
    ) {

        if (listaFotografie.isEmpty()) {
            printer.printInfo("Il profilo non possiede alcuna fotografia.");
            return null;
        }

        // Prepara le opzioni del menu
        List<String> options = new ArrayList<>();

        for (FotografiaBean fotografia : listaFotografie) {
            options.add(fotografia.getNome());
        }
        options.add("Annulla");

        // Stampa a schermo del menù
        printer.printMenu(
                "Seleziona una fotografia",
                options
        );

        // Meccanismo di scelta
        int scelta = reader.readInt(
                "Selezionare una fotografia: ",
                1,
                options.size()
        );

        // Se l'opzione scelta è "Annulla", restituisci null
        if (scelta == options.size()) {
            return null;
        }

        // Altrimenti, restituisci FotografiaBean che corrisponde alla fotografia selezionata
        return listaFotografie.get(scelta - 1);
    }


    private void mostraFotografia(FotografiaBean fotografiaBean){

        printer.printWarning("Rendering delle immagini non supportato in cli.");
        printer.printList(
                "Info fotografia",
                List.of(
                        "Nome: " + fotografiaBean.getNome(),
                        "Fotografo: " + fotografiaBean.getUsernameFotografo(),
                        "Luogo: " + fotografiaBean.getLuogoScatto(),
                        "Data: " + fotografiaBean.getDatiExifBean().getData().format(DATE_FORMATTER),
                        "Orario: " + fotografiaBean.getDatiExifBean().getOrario(),
                        "Modello fotocamera: " + fotografiaBean.getDatiExifBean().getModelloFotocamera(),
                        "Diaframma: " + fotografiaBean.getDatiExifBean().getDiaframma(),
                        "Tempo di posa: " + fotografiaBean.getDatiExifBean().getTempoPosa(),
                        "ISO: " + fotografiaBean.getDatiExifBean().getIso()
                )
        );

        printer.printDescription("descrizione fotografia", fotografiaBean.getDescrizioneFotografia());
    }


    private void gestisciNotifiche(ProfiloFotografoProfessionistaBean profiloFotografoProfessionista){

        // Invoca metodo per l'inizializzazione dello UC estensivo "Gestione Notifiche"
        studioFotografiaController.iniziaGestioneNotifiche();

        // Invoca metodo per verificare se il fotografo amatoriale autenticato possiede o meno notifiche attive
        boolean statoNotifiche =
                studioFotografiaController.verificaStatoNotifiche();

        if (statoNotifiche) {
            printer.printInfo("Notifiche per "
                            +  profiloFotografoProfessionista.getUsername()
                            + " attive."
            );
            printer.printSubheading("Disattiva notifiche");
        } else {
            printer.printInfo("Notifiche per "
                    +  profiloFotografoProfessionista.getUsername()
                    + " non attive."
            );
            printer.printSubheading("Attiva notifiche");
        }

        printer.printMenu(
                null,
                List.of("Conferma", "Annulla")
        );

        int scelta = reader.readInt("Selezionare un'opzione: ", 1, 2);

        if (scelta == 2) {
            printer.printInfo("Operazione annullata.");
            return;
        }

        printer.printInfo("Elaborazione della richiesta in corso...");

        // Invoca metodo per commutare lo stato delle notifiche verso il fotografo selezionato
        studioFotografiaController.switchStatoNotifiche();

        printer.printSuccess("Operazione completata con successo!");
    }


    private void richiediSpiegazioni(ProfiloFotografoProfessionistaBean fotografoSelezionatoBean){

        // Invoca metodo per l'inizializzazione dello UC estensivo "Richiesta Spiegazione"
        studioFotografiaController.iniziaRichiestaSpiegazione();

        printer.printHeader("RICHIESTA SPIEGAZIONE");

        // Invoca metodo per il caricamento della conversazione con il FotografoProfessionista selezionato
        ConversazioneBean conversazioneBean = studioFotografiaController
                .recuperaConversazione();

        // Mostra a schermo il contenuto di ConversazioneBean
        mostraConversazione(conversazioneBean);

        // Meccanismo di scelta
        printer.printMenu(
                "Opzioni disponibili",
                List.of("Scrivi nuovo messaggio",
                        "Indietro")
        );

        int scelta = reader.readInt("Selezionare un'opzione: ", 1, 2);

        if (scelta == 2) {
            printer.printInfo("Uscita dalla conversazione.");
            return;
        }

        // Invoca metodo per l'aggiunta di un nuovo messaggio alla conversazione
        aggiungiRichiestaSpiegazioni(fotografoSelezionatoBean);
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
                                + conversazioneBean.getDataCreazione().format(DATE_TIME_FORMATTER)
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
                == TipologiaProfiloBean.Tipologia.FOTOGRAFO_AMATORIALE) {

            mittente = "Tu";

        } else {
            mittente = conversazioneBean.getUsernameDestinatario();
        }

        String dataInvio = messaggioBean.getDataOrarioInvio().format(DATE_TIME_FORMATTER);

        printer.printMessage(
                mittente,
                dataInvio,
                messaggioBean.getContenuto()
        );
    }


    private void aggiungiRichiestaSpiegazioni(ProfiloFotografoProfessionistaBean fotografoSelezionatoBean){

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

        printer.printInfo("Invio richiesta di spiegazioni in corso...");

        // Invoca metodo per la costruzione del NuovoMessaggioBean
        costruisciNuovoMessaggioBean(contenuto);

        printer.printSuccess("Richiesta di chiarimento inviata con successo!");
    }


    private void costruisciNuovoMessaggioBean(String contenuto){

        NuovoMessaggioBean nuovoMessaggioBean = new NuovoMessaggioBean(contenuto);

        studioFotografiaController.aggiungiNuovaRichiesta(nuovoMessaggioBean);
    }
}
