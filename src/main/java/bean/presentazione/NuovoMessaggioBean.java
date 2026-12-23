package bean.presentazione;

public class NuovoMessaggioBean {

    private final String contenuto;
    private final int indiceConversazione;

    public NuovoMessaggioBean(String contenuto) {
        this.contenuto = contenuto;
        this.indiceConversazione = -1;
    }

    public NuovoMessaggioBean(
            String contenuto,
            int indiceConversazione
    ) {
        this.contenuto = contenuto;
        this.indiceConversazione = indiceConversazione;
    }

    public String getContenuto() {
        return contenuto;
    }

    public int getIndiceConversazione() {
        return indiceConversazione;
    }
}
