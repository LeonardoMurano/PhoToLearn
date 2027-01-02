package exiftoolsservice;

import bean.presentazione.DatiExifBean;
import com.fasterxml.jackson.databind.JsonNode;
import exception.ExifToolsException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ExifToolsResponseMapper {


    public DatiExifBean mappaDatiExif(JsonNode risposta) {

        // recupera il campo metadata da risposta
        JsonNode metadata = risposta.path("metadata");
        // recupera il campo exif da metadata
        JsonNode exif = metadata.path("EXIF");

        // recupera il campo DateTimeOriginal da exif e lo mappa in LocalDateTime
        LocalDateTime dataOra = parseDataOra(
                exif.path("DateTimeOriginal").asText(null)
        );

        return new DatiExifBean(
                dataOra != null ? dataOra.toLocalDate() : null,
                dataOra != null ? dataOra.toLocalTime() : null,
                exif.path("Model").asText(null),
                parseDecimal(exif.path("FNumber")),
                exif.path("ExposureTime").asText(null),
                parseInteger(exif.path("ISO")),
                parseOrientamento(exif.path("Orientation"))
        );
    }


    private LocalDateTime parseDataOra(String valore) {

        // Verifica se il valore è valido
        if (valore == null || valore.isBlank()) {
            return null;
        }

        try {
            // definizione del formatter: contiene il formato EXIF-standard in cui sono espresse data e ora
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss");

            //converte una stringa contenente la data e l'ora espresse in formato Exif in un oggetto LocalDateTime di Java
            return LocalDateTime.parse(valore, formatter);

        } catch (DateTimeParseException ex) {
            throw new ExifToolsException("Formato della data EXIF non riconosciuto.", ex);
        }
    }


    private BigDecimal parseDecimal(JsonNode valore) {

        // Verifica se il campo cercato nel JsonNode esiste e se è dichiarato esplicitamente null
        if (valore.isMissingNode() || valore.isNull()) {
            return null;
        }

        try {
            // Restituisce un BigDecimal che rappresenta il contenuto di valore interpretato come stringa
            return new BigDecimal(valore.asText());

        } catch (NumberFormatException ex) {
            throw new ExifToolsException(
                    "Valore numerico EXIF non valido.", ex
            );
        }
    }


    private Integer parseInteger(JsonNode valore) {

        // Verifica se il campo cercato nel JsonNode esiste e se è dichiarato esplicitamente null
        if (valore.isMissingNode() || valore.isNull()) {
            return null;
        }

        try {
            // Restituisce un Integer che rappresenta il contenuto di valore interpretato come stringa
            return Integer.valueOf(valore.asText());

        } catch (NumberFormatException ex) {
            throw new ExifToolsException(
                    "Valore ISO non valido.", ex
            );
        }
    }


    private Integer parseOrientamento(JsonNode valore) {

        if (valore.isMissingNode() || valore.isNull()) {
            return null;
        }

        String orientamento = valore.asText().trim();

        // Se il servizio restituisce direttamente il valore numerico
        try {
            int valoreNumerico = Integer.parseInt(orientamento);

            if (valoreNumerico >= 1 && valoreNumerico <= 8) {
                return valoreNumerico;
            }

            throw new ExifToolsException(
                    "Valore di orientamento EXIF non valido."
            );

        } catch (NumberFormatException _) {
            // Il valore potrebbe essere una descrizione testuale.
        }

        // Conversione delle descrizioni testuali nei valori EXIF
        return switch (orientamento.toLowerCase(java.util.Locale.ROOT)) {
            case "horizontal (normal)" -> 1;
            case "mirror horizontal" -> 2;
            case "rotate 180" -> 3;
            case "mirror vertical" -> 4;
            case "mirror horizontal and rotate 270 cw" -> 5;
            case "rotate 90 cw" -> 6;
            case "mirror horizontal and rotate 90 cw" -> 7;
            case "rotate 270 cw" -> 8;

            default -> throw new ExifToolsException(
                    "Valore di orientamento EXIF non valido."
            );
        };
    }
}
