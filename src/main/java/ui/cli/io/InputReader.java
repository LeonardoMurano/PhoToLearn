package ui.cli.io;

import java.util.Scanner;

//componente responsabile della ricezione dell'input dell'utente
public class InputReader {

    //riferimento all'oggetto attraverso cui vengono acquisiti i dati inseriti dall'utente
    private final Scanner scanner;
    //riferimento all'oggetto attraverso il quale vengono comunicati eventuali errori o messaggi all'utente
    private final OutputPrinter printer;

    //costruttore InputReadeer
    public InputReader(Scanner scanner, OutputPrinter printer) {
        this.scanner = scanner;
        this.printer = printer;
    }

    public int readInt(String prompt) {
        while (true) {
            //stampa a schermo il contenuto del prompt
            printer.printPrompt(prompt);
            //legge l'intera riga inserita dall'utente, eliminando spazi vuoti iniziali e finali
            String input = scanner.nextLine().trim();
            try {
                //converte la stringa in un intero e ne restituisce il valore
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                //se il valore inserito non è compatibile con un int, stampa errore
                printer.printError("Input non valido. Inserisci un numero intero.");
            }
        }
    }

    public int readInt(String prompt, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Intervallo non valido.");
        }

        while (true) {
            //delega il coordinamento dell'inserimento di un valore intero
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                //se value appartiene al range di valori definiti, ritorna il valore
                return value;
            } else {
                //altrimenti, stampa un errore
                printer.printError("Il valore deve essere compreso tra " + min + " e " + max + ".");
            }
        }
    }

    public String readString(String prompt) {
        //stampa a schermo il contenuto del prompt
        printer.printPrompt(prompt);
        //legge l'intera riga inserita dall'utente, eliminando spazi vuoti iniziali e finali e ne restituisce il valore
        return scanner.nextLine().trim();
    }
}
