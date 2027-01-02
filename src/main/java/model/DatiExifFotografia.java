package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;

public class DatiExifFotografia {

    LocalDate data;
    LocalTime orario;
    String modelloFotocamera;
    BigDecimal diaframma;
    String tempoPosa;
    Integer iso;
    Integer orientamento;

    private static final int MAX_LUNGHEZZA_MODELLO = 100;
    private static final int MAX_LUNGHEZZA_TEMPO_POSA = 30;
    private static final BigDecimal MAX_DIAFRAMMA = new BigDecimal("999.9");


    public DatiExifFotografia(
            LocalDate data,
            LocalTime orario,
            String modelloFotocamera,
            BigDecimal diaframma,
            String tempoPosa,
            Integer iso,
            Integer orientamento
    ) {
        validaModelloFotocamera(modelloFotocamera);
        validaDiaframma(diaframma);
        validaTempoPosa(tempoPosa);
        validaIso(iso);
        validaOrientamento(orientamento);

        this.data = data;
        this.orario = orario;
        this.modelloFotocamera = modelloFotocamera;
        this.diaframma = diaframma;
        this.tempoPosa = tempoPosa;
        this.iso = iso;
        this.orientamento = orientamento;
    }


    // Metodi con responsabilità di validazione degli attributi

    private void validaModelloFotocamera(String modelloFotocamera) {
        if (modelloFotocamera != null
                && modelloFotocamera.length() > MAX_LUNGHEZZA_MODELLO) {
            throw new IllegalArgumentException(
                    "Il modello della fotocamera non può superare 100 caratteri."
            );
        }
    }

    private void validaDiaframma(BigDecimal diaframma) {

        if (diaframma == null) {
            return;
        }

        if (diaframma.compareTo(BigDecimal.ZERO) <= 0
                || diaframma.compareTo(MAX_DIAFRAMMA) > 0) {
            throw new IllegalArgumentException(
                    "Il diaframma deve essere maggiore di zero e non superare 999.9."
            );
        }

        // Verifica se diaframma possiede al più una cifra decimale
        try {
            BigDecimal _ = diaframma.setScale(1, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Il diaframma non può avere più di una cifra decimale significativa.", ex);
        }
    }

    private void validaTempoPosa(String tempoPosa) {
        if (tempoPosa != null
                && tempoPosa.length() > MAX_LUNGHEZZA_TEMPO_POSA) {
            throw new IllegalArgumentException(
                    "Il tempo di posa non può superare 30 caratteri."
            );
        }
    }

    private void validaIso(Integer iso) {
        if (iso != null && iso <= 0) {
            throw new IllegalArgumentException(
                    "Il valore ISO deve essere maggiore di zero."
            );
        }
    }

    private void validaOrientamento(Integer orientamento) {
        if (orientamento != null
                && (orientamento < 1 || orientamento > 8)) {
            throw new IllegalArgumentException(
                    "L'orientamento EXIF deve essere compreso tra 1 e 8."
            );
        }
    }


    // Metodi getter

    public LocalDate getData() {
        return data;
    }

    public LocalTime getOrario() {
        return orario;
    }

    public String getModelloFotocamera() {
        return modelloFotocamera;
    }

    public BigDecimal getDiaframma() {
        return diaframma;
    }

    public String getTempoPosa() {
        return tempoPosa;
    }

    public Integer getIso() {
        return iso;
    }

    public Integer getOrientamento() {
        return orientamento;
    }
}
