package ui.cli.fotografoamatorialecli;

import bean.presentazione.ProfiloBean;
import controller.gestioneprofilo.GestioneProfiloFotografoAmatoriale;
import exception.InvalidInputException;
import ui.cli.AbstractCliView;
import ui.cli.CliView;
import ui.cli.incommoncli.DashboardCliView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GestioneProfiloFotAmCliVIew extends AbstractCliView {

    GestioneProfiloFotografoAmatoriale gestioneProfiloController;

    // riferimento oggetto bean contenente le informazioni sul profilo dell'utente
    ProfiloBean profiloBean;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    @Override
    protected CliView render(){

        while(true) {

            // invoca metodo per la costruzione di GestioneProfiloController
            gestioneProfiloController = engine.getSessionContext().createGestioneProfiloController();

            try{

                // invoca metodo per la presentazione del profilo dell'utente
                mostraProfilo();

                // meccanismo di scelta dell'azione da svolgere
                printer.printMenu(
                        "Opzioni disponibili",
                        List.of(
                                "Modifica profilo",
                                "Torna alla dashboard"
                        )
                );

                int scelta = reader.readInt("Selezionare un'opzione: ", 1, 2);

                if(scelta == 1) {
                    modificaProfilo();
                } else if(scelta == 2) {
                    return new DashboardCliView();
                } else {
                    throw new InvalidInputException("Opzione selezionata non valida.");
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
        profiloBean = gestioneProfiloController.mostraInfoProfilo();

        // presenta le informazioni del profilo dell'utente autenticato
        printer.printHeader("GESTIONE PROFILO");
        printer.printList(
                "Il tuo profilo",
                List.of("username: " + profiloBean.getUsername(),
                        "nome: " + profiloBean.getNome(),
                        "cognome: " + profiloBean.getCognome(),
                        "data di nascita: " + profiloBean.getDataNascita().format(DATE_FORMATTER),
                        "email: " + profiloBean.getEmail()
                )
        );
    }


    private void modificaProfilo(){

        printer.printSubheading("MODIFICA PROFILO");
        printer.printPrompt("Inserire i nuovi valori. Premere INVIO per mantenere quelli attuali.\n");

        String nome = reader.readString("Nome", profiloBean.getNome());

        String cognome = reader.readString("Cognome", profiloBean.getCognome());

        LocalDate dataNascita = reader.readDate("data di nascita", profiloBean.getDataNascita());

        String password = reader.readString("nuova password - INVIO per mantenerla invariata: ");
        if(password.isBlank()){
            password = profiloBean.getPassword();
        }

        // crea un nuovo Bean con tutte le informazioni inserite dall'utente
        ProfiloBean modificheBean =
                new ProfiloBean(
                        profiloBean.getUsername(),
                        nome,
                        cognome,
                        dataNascita,
                        profiloBean.getEmail(),
                        password
                );

        gestioneProfiloController.aggiornaProfilo(modificheBean);

        printer.printSuccess("Profilo aggiornato con successo!");
    }
}
