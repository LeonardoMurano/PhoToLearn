package model;

public class Credenziali {

    private String username;
    private String password;
    private Ruolo ruolo;

    public Credenziali(String username, String password,  Ruolo ruolo) {
        this.username = username;
        this.password = password;
        this.ruolo = ruolo;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }
}
