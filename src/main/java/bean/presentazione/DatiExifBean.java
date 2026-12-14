package bean.presentazione;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class DatiExifBean {

    LocalDate data;
    LocalTime orario;
    String modelloFotocamera;
    BigDecimal diaframma;
    String tempoPosa;
    Integer iso;


    public DatiExifBean(
            LocalDate data,
            LocalTime orario,
            String modelloFotocamera,
            BigDecimal diaframma,
            String tempoPosa,
            Integer iso
    ) {
        this.data = data;
        this.orario = orario;
        this.modelloFotocamera = modelloFotocamera;
        this.diaframma = diaframma;
        this.tempoPosa = tempoPosa;
        this.iso = iso;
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
}
