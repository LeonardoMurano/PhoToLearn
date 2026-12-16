package bean.presentazione;

public class AggiornamentoFotografiaBean extends InfoFacoltativeFotografiaBean {

    int indice;

    public AggiornamentoFotografiaBean(
            String luogo,
            String descrizioneFotografia,
            int indice
    ) {
        super(luogo, descrizioneFotografia);
        this.indice = indice;
    }

    public int getIndice() {
        return indice;
    }
}
