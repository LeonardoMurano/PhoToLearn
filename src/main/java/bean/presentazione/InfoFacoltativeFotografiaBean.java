package bean.presentazione;

public class InfoFacoltativeFotografiaBean {

    private final String luogo;
    private final String descrizioneFotografia;


    public InfoFacoltativeFotografiaBean(
            String luogo,
            String descrizioneFotografia
    ) {
        this.luogo = luogo;
        this.descrizioneFotografia = descrizioneFotografia;
    }


    public String getLuogo() {
        return luogo;
    }

    public String getDescrizioneFotografia() {
        return descrizioneFotografia;
    }
}
