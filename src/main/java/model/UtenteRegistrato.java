package model;

public class UtenteRegistrato {

    private String nome;
    private String cognome;
    private String email;
    private String dataNascita;
    private Credenziali credenziali;

    //costruttore UtenteRegistrato completo
    public UtenteRegistrato(
            String nome,
            String cognome,
            String email,
            String dataNascita,
            Credenziali credenziali
    ) {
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
            String email) {

        this(nome, cognome, email, null, null);
    }
}
