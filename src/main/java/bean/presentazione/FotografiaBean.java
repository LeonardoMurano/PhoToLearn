package bean.presentazione;

public class FotografiaBean extends FileFotografiaBean {

    private final DatiExifBean datiExifBean;
    private final String luogoScatto;
    private final String descrizioneFotografia;
    private final String usernameFotografo;
    private Integer indice;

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
        this.indice = null;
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

    public int getIndice() {
        if (indice == null) {
            throw new IllegalStateException(
                    "L'indice di FotografiaBean non è stato inizializzato."
            );
        }
        return indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }
}
