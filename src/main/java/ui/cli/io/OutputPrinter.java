package ui.cli.io;

import java.util.List;
import java.util.Set;

//classe con responsabilità di stampa sul terminale
public class OutputPrinter {

    private static final String TITLE_SEPARATOR = " --- ";


    public void printHeader(String title) {
        System.out.println("\n========================================");
        System.out.println("  " + title.toUpperCase());
        System.out.println("========================================");
    }


    public void printSubheading(String title) {
        System.out.println("\n------ " + title.toUpperCase() + " ------");
    }


    public void printInfo(String message) {
        System.out.println("[INFO] " + message);
    }


    public void printSuccess(String message) {
        System.out.println("[OK] " + message);
    }


    public void printWarning(String message) {
        System.out.println("[WARNING] " + message);
    }


    public void printError(String message) {
        System.out.println("[ERROR] " + message);
    }


    public void printException(String message, Throwable ex) {
        String errorMsg;

        if (ex.getCause() != null) {
            //se esiste un'eccezione annidata all'interno di quella ricevuta, recupera il messaggio dell'eccezione interna
            errorMsg = ex.getCause().getMessage();
        } else {
            //altrimenti, recupera il messaggio dell'eccezione ricevuta
            errorMsg = ex.getMessage();
        }

        System.out.println("[ERRORE] " + message + errorMsg);
    }


    public void printPrompt(String prompt) {
        System.out.print(prompt);
    }


    public void printBox(String title, String value) {
        System.out.print(title + " [" + value + "]: ");
    }


    public void printDescription(String title, String description) {

        //se title non è null && title non è vuoto, stampa title
        if (title != null && !title.isEmpty()) {
            System.out.println("\n---------- " + title + " ----------");
        } else {
            System.out.println("\n----------------------------------------");
        }
        //stampa la descrizione
        System.out.println(description);
        System.out.println("----------------------------------------");
    }


    public void printMenu(String title, List<String> options) {

        //se title non è null && title non è vuoto, stampa title
        if (title != null && !title.isEmpty()) {
            System.out.println("\n" + TITLE_SEPARATOR + title + TITLE_SEPARATOR);
        } else {
            System.out.println();
        }

        //stampa il menù contenente le varie opzioni
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }
    }


    public void printMenu(String title, Set<String> options) {

        //se title non è null && title non è vuoto, stampa title
        if (title != null && !title.isEmpty()) {
            System.out.println("\n" + TITLE_SEPARATOR + title + TITLE_SEPARATOR);
        } else {
            System.out.println();
        }

        //stampa il menù contenente le varie opzioni
        int i = 1;
        for (String option : options) {
            System.out.println((i++) + ". " + option);
        }
    }


    public void printList(String title, List<String> items) {

        // Se title non è null && title non è vuoto, stampa title
        if (title != null && !title.isEmpty()) {
            System.out.println("\n" + TITLE_SEPARATOR + title + TITLE_SEPARATOR);
        } else {
            System.out.println();
        }

        // stampa l'elenco non numerato di item
        for (int i = 0; i < items.size(); i++) {
            System.out.println("- " + items.get(i));
        }
    }



    public void printMessage(
            String mittente,
            String dataInvio,
            String contenuto
    ) {
        System.out.println("\n----------------------------------------");
        System.out.println(mittente + "  [" + dataInvio + "]");
        System.out.println("----------------------------------------");
        System.out.println(contenuto);
        System.out.println("----------------------------------------");
    }

}
