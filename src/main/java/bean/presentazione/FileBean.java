package bean.presentazione;

import java.util.Arrays;
import java.util.Objects;

public class FileBean {

    private final byte[] contenuto;

    // costruttore per la creazione di FileBean
    public  FileBean(byte[] contenuto) {

        this.contenuto = Arrays.copyOf(
                Objects.requireNonNull(contenuto),
                contenuto.length
        );
    }

    // costruttore per la copia di FileBean esistente
    public FileBean(FileBean fileBean) {

        Objects.requireNonNull(fileBean);

        byte[] contenutoOriginale = fileBean.getContenuto();

        this.contenuto = Arrays.copyOf(
                Objects.requireNonNull(contenutoOriginale),
                contenutoOriginale.length
        );
    }


    public byte[] getContenuto() {
        return Arrays.copyOf(contenuto, contenuto.length);
    }
}
