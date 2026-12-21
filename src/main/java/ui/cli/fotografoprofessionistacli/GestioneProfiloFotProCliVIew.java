package ui.cli.fotografoprofessionistacli;

import bean.presentazione.*;
import controller.gestioneprofilo.GestioneProfiloFotografoProfessionista;
import exception.InvalidInputException;
import model.Fotografia;
import ui.cli.AbstractCliView;
import ui.cli.CliView;
import ui.cli.incommoncli.DashboardCliView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GestioneProfiloFotProCliVIew extends AbstractCliView {

    GestioneProfiloFotografoProfessionista gestioneProfiloController;

    // riferimento oggetto bean contenente le informazioni sul profilo dell'utente
    ProfiloFotografoProfessionistaBean profiloBean;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    @Override
    protected CliView render(){

        while(true) {
            // invoca metodo per la costruzione di GestioneProfiloController
            gestioneProfiloController = engine.getSessionContext().createGestioneProfiloController();

            try {

                // invoca metodo per la presentazione del profilo dell'utente
                mostraProfilo();

                // meccanismo di scelta dell'azione da svolgere
                printer.printMenu(
                        "Opzioni disponibili",
                        List.of(
                                "Modifica profilo",
                                "Gestisci fotografie del profilo",
                                "Torna alla dashboard"
                        )
                );

                int scelta = reader.readInt("Selezionare un'opzione: ", 1, 3);

                switch (scelta) {
                    case 1 -> modificaProfilo();
                    case 2 -> gestisciFotografieProfilo();
                    case 3 -> {
                        return new DashboardCliView();
                    }
                    default -> throw new InvalidInputException("Opzione selezionata non valida.");
                }

            }catch(Exception ex){
                //stampa a schermo messaggio di errore
                printer.printException("Errore nella gestione del profilo: ", ex);
                //restituisce DashboardCli
                return new DashboardCliView();
            }
        }
    }


    private void mostraProfilo() {

        // invoca metodo che restituisce le informazioni del profilo dell'utente autenticato
        ProfiloBean infoProfiloBean = gestioneProfiloController.mostraInfoProfilo();

        // presenta le informazioni del profilo dell'utente autenticato
        if (infoProfiloBean instanceof ProfiloFotografoProfessionistaBean profiloProfessionistaBean) {

            this.profiloBean = profiloProfessionistaBean;

            printer.printHeader("GESTIONE PROFILO");
            printer.printList(
                    "Il tuo profilo",
                    List.of("username: " + profiloBean.getUsername(),
                            "nome: " + profiloBean.getNome(),
                            "cognome: " + profiloBean.getCognome(),
                            "data di nascita: " + profiloBean.getDataNascita().format(DATE_FORMATTER),
                            "email: " + profiloBean.getEmail(),
                            "tematiche: " + String.join(", ", profiloBean.getTematiche()) /* Set<Tematica>-->String da String.join() */
                    )
            );
            printer.printDescription("descrizione profilo", profiloBean.getDescrizioneProfilo());
        }else{
            throw new IllegalStateException("Sessione utente inconsistente.");
        }
    }


    private void modificaProfilo(){

        printer.printSubheading("MODIFICA PROFILO");
        printer.printPrompt("Inserire i nuovi valori. Premere INVIO per mantenere quelli attuali.\n");

        String nome = reader.readString("Nome", profiloBean.getNome());

        String cognome = reader.readString("Cognome", profiloBean.getCognome());

        LocalDate dataNascita = reader.readDate("data di nascita", profiloBean.getDataNascita());

        String descrizioneProfilo = reader.readDescription(
                "descrizione profilo",
                "nuova descrizione - INVIO per mantenerla invariata; 0 per svuotarla:",
                profiloBean.getDescrizioneProfilo()
        );

        // recupera il Set di tematiche disponibili
        Set<String> tematicheDisponibili = gestioneProfiloController.tematicheToBean().getTematiche();
        // converte il Set di tematiche disponibili in una List (necessario per poter mappare gli indici sulle descrizioni delle tematiche)
        List<String> tematiche = new ArrayList<>(tematicheDisponibili);
        // richiede all'utente di selezionare le tematiche trattate
        printer.printMenu("Tematiche disponibili:", tematiche);
        Set<String> selezionate = reader.readMultipleSelection(
                "selezionare le tematiche trattate (es: 1,3,4) - INVIO per mantenerle invariate; 0 per deselezionarle tutte: ",
                tematiche,
                profiloBean.getTematiche()
        );

        String password = reader.readString("nuova password - INVIO per mantenerla invariata: ");
        if(password.isBlank()) {
            password = profiloBean.getPassword();
        }


        // crea il bean contenente le informazioni comuni a tutti gli utenti aggiornate
        ProfiloBean modificheComuniBean = new ProfiloBean(
                profiloBean.getUsername(),
                nome,
                cognome,
                dataNascita,
                profiloBean.getEmail(),
                password
        );
        // Estende il bean con le informazioni specifiche del fotografo professionista
        ProfiloFotografoProfessionistaBean modificheBean = new ProfiloFotografoProfessionistaBean(
                        modificheComuniBean,
                        descrizioneProfilo,
                        selezionate
        );


        // invoca metodo del controller per apportare le modifiche al profilo
        gestioneProfiloController.aggiornaProfilo(modificheBean);

        printer.printSuccess("Profilo aggiornato con successo!");
    }


    private void gestisciFotografieProfilo(){

        // invoca metodo responsabile della creazione del controller inerente lo UC estensivo "Gestione Fotografie Profilo"
        gestioneProfiloController.iniziaGestioneFotografieProfilo();

        printer.printSubheading("GESTIONE FOTOGRAFIE DEL PROFILO");

        // meccanismo di scelta dell'azione da svolgere
        printer.printMenu(
                "Opzioni disponibili",
                List.of(
                        "Aggiungi fotografia",
                        "Modifica fotografia",
                        "Elimina fotografia",
                        "Annulla"
                )
        );

        int scelta = reader.readInt("Selezionare un'opzione: ", 1, 4);

        switch (scelta) {
            case 1 -> aggiungiFotografia();
            case 2 -> modificaFotografia();
            case 3 -> eliminaFotografia();
            case 4 -> {}
            default -> throw new InvalidInputException("Opzione selezionata non valida.");
        }
    }


    private void aggiungiFotografia(){

        printer.printSubheading("AGGIUNTA FOTOGRAFIA");

        // l'utente fornisce il pathname dell'immagine da inserire
        String pathname = reader.readString(
                "Inserire il pathname dell'immagine (estensioni ammesse: '.jpg', '.JPG', '.jpeg', '.JPEG'): "
        );

        printer.printInfo("Elaborazione fotografia in corso...");

        // invoca metodo per iniziare l'aggiunta della fotografia
        iniziaAggiuntaFotografia(pathname);

        printer.printInfo("Elaborazione fotografia completata.");

        // l'utente fornisce il luogo di scatto e una descrizione della nuova fotografia
        String luogo = reader.readString("Aggiungere il luogo di scatto (facoltativo): ", "");
        String descrizioneFotografia = reader.readDescription("Aggiungere una descrizione (facoltativo): ");

        printer.printInfo("Finalizzazione aggiunta fotografia...");

        // invoca metodo per concludere l'aggiunta della fotografia
        FotografiaBean fotografiaBean = ConcludiAggiuntaFotografia(luogo, descrizioneFotografia);

        printer.printInfo("Fotografia aggiunta con successo!");
        // invoca metodo per la stampa a schermo delle informazioni contenute in FotografiaBean
        mostraFotografia(fotografiaBean);
    }


    private void iniziaAggiuntaFotografia(String pathname){

        // crea nuovo PathnameBean
        PathnameBean pathnameBean = new PathnameBean(pathname);

        // invoca metodo per il caricamento della fotografia
        gestioneProfiloController.caricaFotografia(pathnameBean);
    }


    private FotografiaBean ConcludiAggiuntaFotografia(String luogo, String descrizioneFotografia){

        // crea nuovo InfoFacoltativeFotografiaBean
        InfoFacoltativeFotografiaBean infoFacoltativeFotografiaBean = new InfoFacoltativeFotografiaBean(
                luogo,
                descrizioneFotografia
        );

        // invoca metodo per la conclusione dell'aggiunta di una fotografia
        return gestioneProfiloController.completaCaricamentoFotografia(infoFacoltativeFotografiaBean);
    }


    private void eliminaFotografia(){

        printer.printSubheading("ELIMINA FOTOGRAFIA");

        // Invoca metodo per far selezionare all'utente una fotografia del proprio profilo
        FotografiaBean fotografiaSelezionata = selezionaFotografia();

        // Se il valore restituito è null non è stata selezionata alcuna fotografia
        if (fotografiaSelezionata == null) {
            return;
        }

        // Mostra le informazioni della fotografia selezionata
        mostraFotografia(fotografiaSelezionata);

        // Stampa a schermo delle opzioni disponibili
        printer.printMenu(
                "Eliminazione",
                List.of("Conferma",
                        "Annulla"
                )
        );

        // Meccanismo di scelta
        int scelta = reader.readInt(
                "Selezionare una fotografia: ",
                1,
                2
        );

        if (scelta == 1) {

            gestioneProfiloController.eliminaFotografia(fotografiaSelezionata);
            printer.printSuccess("Fotografia eliminata con successo!");
        }
    }


    private void modificaFotografia(){

        printer.printSubheading("MODIFICA FOTOGRAFIA");

        // Invoca metodo per far selezionare all'utente una fotografia del proprio profilo
        FotografiaBean fotografiaSelezionata = selezionaFotografia();

        // Se il valore restituito è null non è stata selezionata alcuna fotografia
        if (fotografiaSelezionata == null) {
            return;
        }

        // Mostra le informazioni della fotografia selezionata
        mostraFotografia(fotografiaSelezionata);

        printer.printPrompt("Inserire i nuovi valori. Premere INVIO per mantenere quelli attuali.\n");
        // l'utente aggiorna le informazioni della fotografia selezionata
        String luogo = reader.readString("Luogo di scatto: ", fotografiaSelezionata.getLuogoScatto());
        String descrizioneFotografia = reader.readDescription(
                "descrizione fotografia",
                "nuova descrizione - INVIO per mantenerla invariata; 0 per svuotarla:",
                fotografiaSelezionata.getDescrizioneFotografia()
        );

        // Apporta le modifiche alla fotografia selezionata
        FotografiaBean fotografiaAggiornata = apportaModifiche(luogo, descrizioneFotografia, fotografiaSelezionata.getIndice());

        printer.printSuccess("Fotografia aggiornata con successo!");

        // Mostra le informazioni della fotografia selezionata
        mostraFotografia(fotografiaAggiornata);
    }


    private FotografiaBean apportaModifiche(String nuovoLuogo, String nuovaDescrizioneFotografia, int indice){

        // crea nuovo AggiornamentoFotografiaBean
        InfoFacoltativeFotografiaBean aggiornamentoFotografiaBean = new InfoFacoltativeFotografiaBean(
                nuovoLuogo,
                nuovaDescrizioneFotografia,
                indice
        );

        // invoca metodo per apportare l'aggiornamento di una fotografia
        return gestioneProfiloController.completaAggiornamentoFotografia(aggiornamentoFotografiaBean);
    }


    private FotografiaBean selezionaFotografia() {

        // Invoca metodo che restituisce una lista delle fotografie composte dal FotografoProfessionista
        List<FotografiaBean> listaFotografieProfilo = gestioneProfiloController.mostraListaFotografieProfilo();

        if (listaFotografieProfilo.isEmpty()) {
            printer.printInfo("Il profilo non possiede alcuna fotografia.");
            return null;
        }

        // Prepara le opzioni del menu
        List<String> options = new ArrayList<>();

        for (FotografiaBean fotografia : listaFotografieProfilo) {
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
        return listaFotografieProfilo.get(scelta - 1);
    }


    private void mostraFotografia(FotografiaBean fotografiaBean){

        printer.printWarning("Rendering delle immagini non supportato in cli.");
        printer.printList(
                "La tua fotografia",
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
}
