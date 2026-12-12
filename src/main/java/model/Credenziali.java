package model;

import exception.InvalidInputException;

public class Credenziali {

    private final String username;
    private final String password;
    private final Ruolo ruolo;

    public Credenziali(String username, String password,  Ruolo ruolo) {

        validaCredenziali(username, password, ruolo);

        this.username = username;
        this.password = password;
        this.ruolo = ruolo;
    }


    private void validaCredenziali(
            String username,
            String password,
            Ruolo ruolo
    ) {

        if (username == null || username.isBlank() || username.length() < 4 || username.length() > 20) {
            throw new InvalidInputException("Username non valido");
        }

        if (password == null || password.isBlank() || password.length() < 8 || password.length() > 32) {
            throw new InvalidInputException("Password non valida");
        }

        //ruolo istanza di enum Ruolo: gli unici altri valori che può assumere appartengono a esso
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
}
