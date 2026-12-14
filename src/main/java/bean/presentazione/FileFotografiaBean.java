package bean.presentazione;

public class FileFotografiaBean extends FileBean{

    private final String nome;


    public FileFotografiaBean(
            byte[] contenuto,
            String nome
    ){
        super(contenuto);
        this.nome = nome;
    }

    public FileFotografiaBean(
            FileBean fileBean,
            String nome
    ){
        super(fileBean);
        this.nome = nome;
    }


    public String getNome() {
        return nome;
    }
}
