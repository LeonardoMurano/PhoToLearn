package model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Messaggio{

    private final int numeroMessaggio;
    private final UtenteRegistrato mittente;
    private final String contenuto;
    private final LocalDateTime dataOrarioInvio;


    public Messaggio(
            int numeroMessaggio,
            UtenteRegistrato mittente,
            String contenuto,
            LocalDateTime dataOrarioInvio
    ) {

        this.numeroMessaggio = numeroMessaggio;
        this.mittente = Objects.requireNonNull(mittente);
        this.contenuto = validaContenuto(contenuto);
        this.dataOrarioInvio = Objects.requireNonNull(dataOrarioInvio);
    }


    private String validaContenuto(String contenuto) {
        Objects.requireNonNull(contenuto);

        if (contenuto.isBlank() || contenuto.length() > 250) {
            throw new IllegalArgumentException(
                    "Il messaggio deve contenere da 1 a 250 caratteri."
            );
        }

        return contenuto;
    }


    public int getNumeroMessaggio() {
        return numeroMessaggio;
    }

    public UtenteRegistrato getMittente() {
        return mittente;
    }

    public String getContenuto() {
        return contenuto;
    }

    public LocalDateTime getDataOrarioInvio() {
        return dataOrarioInvio;
    }
}