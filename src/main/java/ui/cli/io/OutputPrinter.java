package ui.cli.io;

import java.util.List;

//classe con responsabilità di stampa sul terminale
public class OutputPrinter {

    public void printHeader(String title) {
        System.out.println("\n========================================");
        System.out.println("  " + title.toUpperCase());
        System.out.println("========================================");
    }

    public void printInfo(String message) {
        System.out.println("[INFO] " + message);
    }

    public void printError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public void printPrompt(String prompt) {
        System.out.print(prompt);
    }

    public void printMenu(String title, List<String> options) {
        //se title non è null && title non è vuoto, stampa title
        if (title != null && !title.isEmpty()) {
            System.out.println("\n--- " + title + " ---");
        } else {
            System.out.println();
        }

        //stampa il menù contenente le varie opzioni
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }
    }


}
