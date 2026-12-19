package model;

import exception.InvalidInputException;

public class Credenziali {

    private final String username;
    private final String password;
    private final Ruolo ruolo;

    private static final String PASSWORD_HIDDEN = "PASSWORD_HIDDEN";

    public Credenziali(String username, String password,  Ruolo ruolo) {

        validaUsername(username);
        validaPassword(password);
        validaRuolo(ruolo);

        this.username = username;
        this.password = password;
        this.ruolo = ruolo;
    }

    // Costruttore per la creazione di Credenziali in cui password non viene valorizzata
    public Credenziali(String username,  Ruolo ruolo) {

        validaUsername(username);
        validaRuolo(ruolo);

        this.username = username;
        this.password = PASSWORD_HIDDEN;
        this.ruolo = ruolo;
    }


    private void validaUsername(String username){

        if (username == null
                || username.isBlank()
                || username.length() < 4
                || username.length() > 20
        ) {
            throw new InvalidInputException("Username non valido");
        }
    }

    private void validaPassword(String password){

        if (password == null
                || password.isBlank()
                || password.length() < 8
                || password.length() > 32
                || password.equals(PASSWORD_HIDDEN)
        ) {
            throw new InvalidInputException("Password non valida");
        }
    }

    private void validaRuolo(Ruolo ruolo){

        //ruolo istanza di enum Ruolo: gli unici valori !=null che può assumere appartengono a esso
        if (ruolo == null) {
            throw new InvalidInputException("Ruolo non valido");
        }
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


    public boolean isPasswordHidden() {
        return password.equals(PASSWORD_HIDDEN);
    }
}
