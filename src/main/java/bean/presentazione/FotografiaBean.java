package bean.presentazione;

public class FotografiaBean extends FileFotografiaBean {

    private final DatiExifBean datiExifBean;
    private final String luogoScatto;
    private final String descrizioneFotografia;
    private final String usernameFotografo;

    public FotografiaBean(
            DatiExifBean datiExifBean,
            byte[] contenuto,
            String nome,
            String luogoScatto,
            String descrizioneFotografia,
            String usernameFotografo
    ) {
        super(contenuto, nome);
        this.datiExifBean = datiExifBean;
        this.luogoScatto = luogoScatto;
        this.descrizioneFotografia = descrizioneFotografia;
        this.usernameFotografo = usernameFotografo;
    }


    public DatiExifBean getDatiExifBean() {
        return datiExifBean;
    }

    public String getLuogoScatto() {
        return luogoScatto;
    }

    public String getDescrizioneFotografia() {
        return descrizioneFotografia;
    }

    public String getUsernameFotografo() {
        return usernameFotografo;
    }
}
