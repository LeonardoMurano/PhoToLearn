package bean.presentazione;

public class NuovoMessaggioBean {

    private final String contenuto;

    public NuovoMessaggioBean(String contenuto) {
        this.contenuto = contenuto;
    }

    public String getContenuto() {
        return contenuto;
    }
}
