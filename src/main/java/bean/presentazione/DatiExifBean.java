package bean.presentazione;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class DatiExifBean {

    private final LocalDate data;
    private final LocalTime orario;
    private final String modelloFotocamera;
    private final BigDecimal diaframma;
    private final String tempoPosa;
    private final Integer iso;
    private final Integer orientamento;


    public DatiExifBean(
            LocalDate data,
            LocalTime orario,
            String modelloFotocamera,
            BigDecimal diaframma,
            String tempoPosa,
            Integer iso,
            Integer orientamento
    ) {
        this.data = data;
        this.orario = orario;
        this.modelloFotocamera = modelloFotocamera;
        this.diaframma = diaframma;
        this.tempoPosa = tempoPosa;
        this.iso = iso;
        this.orientamento = orientamento;
    }


    public LocalDate getData() {
        return data;
    }

    public LocalTime getOrario(){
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
