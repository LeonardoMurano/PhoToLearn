package bean.presentazione;

public class FotografiaBean extends FileBean{

    private final String nome;

    public FotografiaBean(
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
