package model;

import exception.InvalidInputException;

import java.time.LocalDate;

public class UtenteRegistrato {

    private String nome;
    private String cognome;
    private String email;
    private LocalDate dataNascita;
    private Credenziali credenziali;

    //costruttore UtenteRegistrato completo
    public UtenteRegistrato(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali
    ) {

        validaDatiAnagrafici(nome, cognome, email, dataNascita);

        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.dataNascita = dataNascita;
        this.credenziali = credenziali;
    }

    //costruttore UtenteRegistrato con dataNascita e credenziali impostate a null
    public UtenteRegistrato(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita) {

        this(nome, cognome, email, dataNascita, null);
    }

    //costruttore UtenteRegistrato che costruisce l'oggetto Credenziali che compone
    public UtenteRegistrato(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            String username,
            String password,
            Ruolo ruolo){

        this(nome, cognome, email, dataNascita, new Credenziali(username, password, ruolo));
    }


    private void validaDatiAnagrafici(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita
    ) {

        if (nome == null || nome.isBlank() || nome.length() > 20) {
            throw new InvalidInputException("Nome non valido");
        }

        if (cognome == null || cognome.isBlank() || cognome.length() > 20) {
            throw new InvalidInputException("Cognome non valido");
        }

        if (email == null || email.length() > 254 ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new InvalidInputException("Email non valida");
        }

        if (dataNascita == null || dataNascita.isAfter(LocalDate.now())) {
            throw new InvalidInputException("Data di nascita non valida");
        }
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public Credenziali getCredenziali() {
        return credenziali;
    }
}
