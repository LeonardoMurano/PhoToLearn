package ui.cli.io;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.regex.Pattern;

//componente responsabile della ricezione dell'input dell'utente
public class InputReader {

    //riferimento all'oggetto attraverso cui vengono acquisiti i dati inseriti dall'utente
    private final Scanner scanner;
    //riferimento all'oggetto attraverso il quale vengono comunicati eventuali errori o messaggi all'utente
    private final OutputPrinter printer;
    //riferimento all'oggetto responsabile di convertire String nel formato "dd/MM/yyyy" (LocalDate)
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    //riferimento all'oggetto responsabile di verificare la validità sintattica di un'indirizzo email
    private static final Pattern emailPattern = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");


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


    public LocalDate readDate(String prompt) {

        while (true) {
            //stampa a schermo il contenuto del prompt
            printer.printPrompt(prompt);
            //legge l'intera riga inserita dall'utente
            String input = scanner.nextLine();

            try {
                //restituisce la stringa convertita in un dato Java di tipo LocalDate
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException ex) {
                printer.printError("Data non valida. Inserire una data nel formato gg/MM/aaaa.");
            }
        }
    }


    public String readEmail(String prompt) {

        while (true) {
            //stampa a schermo il contenuto del prompt
            printer.printPrompt(prompt);
            //legge l'intera riga inserita dall'utente, eliminando spazi vuoti iniziali e finali
            String email = scanner.nextLine().trim();

            //se la stringa inserita è sintatticamente corretta, ne restituisce il valore
            if (emailPattern.matcher(email).matches()) {
                return email;
            }

            printer.printError("Indirizzo email non valido.");
        }
    }
}
