package model;

import exception.FotografiaException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

public class Fotografia {


    private final String nome;
    private final byte[] contenuto;
    private DatiExifFotografia datiExifFotografia;

    private final static int DIMENSIONE_NOME_MAX = 255;
    private final static int DIMENSIONE_CONTENUTO_MIN = 0;
    private final static int DIMENSIONE_CONTENUTO_MAX = 16_777_215;


    // Costruttore Fotografia
    public Fotografia(
            String nome,
            byte[] contenuto
    ) {
        validaDatiFotografia(nome, contenuto);

        this.nome = nome;
        this.contenuto =  Arrays.copyOf(contenuto, contenuto.length);;
    }


    public void validaDatiFotografia(
            String nome,
            byte[] contenuto
    ){
        if (nome == null || nome.isBlank() || nome.length() > DIMENSIONE_NOME_MAX) {
            throw new FotografiaException("Nome della fotografia non valido.");
        }

        if (contenuto == null || contenuto.length == DIMENSIONE_CONTENUTO_MIN || contenuto.length > DIMENSIONE_CONTENUTO_MAX) {
            throw new FotografiaException("Dimensione della fotografia non valida.");
        }
    }


    // Setter del riferimento all'istanza di DatiExifFotografia composta
    public void setDatiExifFotografia(
            LocalDate data,
            LocalTime orario,
            String modelloFotocamera,
            BigDecimal diaframma,
            String tempoPosa,
            Integer iso
    ) {
        // costruisce l'istanza di DatiExifFotografia composta da Fotografia
        this.datiExifFotografia = new DatiExifFotografia(
                data,
                orario,
                modelloFotocamera,
                diaframma,
                tempoPosa,
                iso
        );
    }
}
