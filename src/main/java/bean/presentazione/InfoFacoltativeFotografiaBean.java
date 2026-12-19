package bean.presentazione;

public class InfoFacoltativeFotografiaBean {

    private final String luogo;
    private final String descrizioneFotografia;
    private final Integer indice;


    public InfoFacoltativeFotografiaBean(
            String luogo,
            String descrizioneFotografia
    ) {
        this.luogo = luogo;
        this.descrizioneFotografia = descrizioneFotografia;
        this.indice = null;
    }

    public InfoFacoltativeFotografiaBean(
            String luogo,
            String descrizioneFotografia,
            int indice
    ) {
        this.luogo = luogo;
        this.descrizioneFotografia = descrizioneFotografia;
        this.indice = indice;
    }


    public String getLuogo() {
        return luogo;
    }

    public String getDescrizioneFotografia() {
        return descrizioneFotografia;
    }

    public int getIndice() {
        if (indice == null) {
            throw new IllegalStateException(
                    "L'indice di FotografiaBean non è stato inizializzato."
            );
        }
        return indice;
    }

}
