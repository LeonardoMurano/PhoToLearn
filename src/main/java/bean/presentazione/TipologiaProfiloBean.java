package bean.presentazione;

public class TipologiaProfiloBean {

    public enum Tipologia {
        FOTOGRAFO_AMATORIALE,
        FOTOGRAFO_PROFESSIONISTA
    }

    private final Tipologia tipologia;

    public TipologiaProfiloBean(Tipologia tipologia) {
        this.tipologia = tipologia;
    }

    public Tipologia getTipologia() {
        return tipologia;
    }
}
