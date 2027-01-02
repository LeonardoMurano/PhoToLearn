package model;

import exception.FotografiaException;
import exception.InvalidInputException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

public class Fotografia {

    private final String nome;
    private final byte[] contenuto;
    private DatiExifFotografia datiExifFotografia;
    private String luogoScatto;
    private String descrizioneFotografia;

    private static final int DIMENSIONE_NOME_MAX = 255;
    private static final int DIMENSIONE_CONTENUTO_MIN = 0;
    private static final int DIMENSIONE_CONTENUTO_MAX = 4_194_304;
    private static final String ESTENSIONE_JPG = ".jpg";
    private static final String ESTENSIONE_JPEG = ".jpeg";
    private static final int DIMENSIONE_LUOGO_MAX = 100;
    private static final int DIMENSIONE_DESCRIZIONE_MAX = 250;


    // Costruttori Fotografia

    public Fotografia(
            String nome,
            byte[] contenuto
    ) {
        validaNome(nome);
        validaContenuto(contenuto);

        this.nome = nome;
        this.contenuto =  Arrays.copyOf(contenuto, contenuto.length);
    }

    public Fotografia(
            String nome,
            byte[] contenuto,
            String luogoScatto,
            String descrizioneFotografia
    ) {
        validaNome(nome);
        validaContenuto(contenuto);
        validaLuogoScatto(luogoScatto);
        validaDescrizione(descrizioneFotografia);

        this.nome = nome;
        this.contenuto =  Arrays.copyOf(contenuto, contenuto.length);
        this.luogoScatto = luogoScatto;
        this.descrizioneFotografia = descrizioneFotografia;
    }


    // Metodi di validazione degli attributi settati

    private void validaNome(String nome) {

        if (nome == null
                || nome.isBlank()
                || nome.length() > DIMENSIONE_NOME_MAX
        ) {
            throw new InvalidInputException("Nome della fotografia non valido.");
        }

        String nomeMinuscolo = nome.toLowerCase();
        if (!nomeMinuscolo.endsWith(ESTENSIONE_JPG)
                && !nomeMinuscolo.endsWith(ESTENSIONE_JPEG)) {
            throw new FotografiaException(
                    "Estensione della fotografia non valida: sono ammesse estensioni '.jpg', '.JPG', '.jpeg', '.JPEG'."
            );
        }
    }

    private void validaContenuto(byte[] contenuto){

        if (contenuto == null
                || contenuto.length == DIMENSIONE_CONTENUTO_MIN
                || contenuto.length > DIMENSIONE_CONTENUTO_MAX
        ) {
            throw new FotografiaException("Dimensione della fotografia non valida.");
        }
    }

    public void validaLuogoScatto(String luogoScatto){

        if (luogoScatto != null
                && luogoScatto.length() > DIMENSIONE_LUOGO_MAX) {

            throw new InvalidInputException(
                    "Il luogo dello scatto non può superare " + DIMENSIONE_LUOGO_MAX + " caratteri."
            );
        }
    }

    public void validaDescrizione(String descrizioneFotografia){

        if (descrizioneFotografia != null
                && descrizioneFotografia.length() > DIMENSIONE_DESCRIZIONE_MAX) {

            throw new InvalidInputException(
                    "La descrizione non può superare " + DIMENSIONE_DESCRIZIONE_MAX + " caratteri."
            );
        }
    }


    // Metodi setter

    public void setDatiExifFotografia(
            LocalDate data,
            LocalTime orario,
            String modelloFotocamera,
            BigDecimal diaframma,
            String tempoPosa,
            Integer iso,
            Integer orientamento
    ) {
        // costruisce l'istanza di DatiExifFotografia composta da Fotografia
        this.datiExifFotografia = new DatiExifFotografia(
                data,
                orario,
                modelloFotocamera,
                diaframma,
                tempoPosa,
                iso,
                orientamento
        );
    }

    public void setLuogoScatto(String luogoScatto) {
        validaLuogoScatto(luogoScatto);
        this.luogoScatto = luogoScatto;
    }

    public void setDescrizione(String descrizioneFotografia) {
        validaDescrizione(descrizioneFotografia);
        this.descrizioneFotografia = descrizioneFotografia;
    }


    // Metodi getter

    public String getNome(){
        return nome;
    }

    public byte[] getContenuto(){
        return Arrays.copyOf(contenuto, contenuto.length);
    }

    public DatiExifFotografia getDatiExifFotografia(){
        return datiExifFotografia;
    }

    public String getLuogoScatto(){
        return luogoScatto;
    }

    public String getDescrizioneFotografia(){
        return descrizioneFotografia;
    }
}
