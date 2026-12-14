package ui.cli.io;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

//componente responsabile della ricezione dell'input dell'utente
public class InputReader {

    //riferimento all'oggetto attraverso cui vengono acquisiti i dati inseriti dall'utente
    private final Scanner scanner;
    //riferimento all'oggetto attraverso il quale vengono comunicati eventuali errori o messaggi all'utente
    private final OutputPrinter printer;
    //riferimento all'oggetto responsabile di convertire String nel formato "dd/MM/yyyy" (LocalDate)
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");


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
            } catch (NumberFormatException _) {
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


    public String readString(String prompt, String defaultValue) {

        // se il default value non è "" ne stampa il contenuto in un box
        if(defaultValue.isEmpty()) {
            printer.printPrompt(prompt);
        } else {
            printer.printBox(prompt, defaultValue);
        }
        //legge l'intera riga inserita dall'utente, eliminando spazi vuoti iniziali e finali e ne restituisce il valore
        String input = scanner.nextLine().trim();

        //se input.isEmpty()==true restituisce il defaultValue, altrimenti restituisce input
        if (input.isEmpty()) {
            return defaultValue;
        } else {
            return input;
        }
    }


    public String readDescription(String prompt) {

        printer.printPrompt(prompt + "\n");

        String input = scanner.nextLine().trim();

        // INVIO: restituisce defaultValue
        if (input.isEmpty()) {
            return "";
        }

        // altrimenti, restituisce input
        return input;
    }


    public String readDescription(String title, String prompt, String defaultValue) {

        //stampa a schermo il defaultValue seguito dal prompt
        printer.printDescription(title, defaultValue);
        printer.printPrompt(prompt + "\n");

        String input = scanner.nextLine().trim();

        // INVIO: restituisce defaultValue
        if (input.isEmpty()) {
            return defaultValue;
        }

        // 0: svuota la descrizione
        if (input.equals("0")) {
            return "";
        }

        // altrimenti, restituisce input
        return input;
    }


    public Set<String> readMultipleSelection(String prompt, List<String> options, Set<String> defaultValues) {

        // richiede all'utente di inserire un input
        String input = readString(prompt);


        // INVIO: restituisce selezione di default
        if (input.isBlank()) {
            return new HashSet<>(defaultValues);
        }

        Set<String> selezionate = new HashSet<>();

        // 0: nessuna opzione selezionata
        if (input.trim().equals("0")) {
            return selezionate;
        }


        // suddivide input in varie sottostringhe, utilizzando come separatore ","
        // per ogni sottostringa ottenuta esegue il ciclo for
        for (String valore : input.split(",")) {

            try {
                //converte la stringa in un intero dopo aver eliminato spazi iniziali e finali presenti in essa
                int indice = Integer.parseInt(valore.trim());

                // verifica la validità dell'indice inserito
                if (indice < 1 || indice > options.size()) {
                    throw new IllegalArgumentException("Indice non valido: " + indice);
                }

                // Recupera la descrizione associata all'indice inserito e la aggiunge in selezionate
                selezionate.add(options.get(indice - 1));

            } catch (NumberFormatException _) {
                throw new IllegalArgumentException("Selezione multipla attuale non valida.");
            }
        }

        // restituisce un Set contenente le descrizioni delle opzioni selezionate
        return selezionate;
    }


    public LocalDate readDate(String prompt) {

        while (true) {
            //stampa a schermo il contenuto del prompt
            printer.printPrompt(prompt);
            //legge l'intera riga inserita dall'utente
            String input = scanner.nextLine();

            try {
                //restituisce la stringa convertita in un dato Java di tipo LocalDate
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException _) {
                printer.printError("Data non valida. Inserire una data nel formato gg/MM/aaaa.");
            }
        }
    }


    public LocalDate readDate(String prompt, LocalDate defaultValue) {

        while (true) {
            //stampa a schermo il contenuto del prompt
            printer.printBox(prompt, defaultValue.format(DATE_FORMATTER));
            //legge l'intera riga inserita dall'utente
            String input = scanner.nextLine();

            //se input.isEmpty()==true restituisce il defaultValue, altrimenti restituisce input
            if (input.isEmpty()) {
                return defaultValue;
            }else {
                try {
                    //restituisce la stringa convertita in un dato Java di tipo LocalDate
                    return LocalDate.parse(input, DATE_FORMATTER);
                } catch (DateTimeParseException _) {
                    printer.printError("Data non valida. Inserire una data nel formato gg/MM/aaaa.");
                }
            }
        }
    }
}
