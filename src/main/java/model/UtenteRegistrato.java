package model;

public class UtenteRegistrato {

    private String nome;
    private String cognome;
    private String email;
    private String dataNascita;
    private Credenziali credenziali;

    public UtenteRegistrato(String nome, String cognome, String email, String dataNascita, Credenziali credenziali) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.dataNascita = dataNascita;
        this.credenziali = credenziali;
    }
}
