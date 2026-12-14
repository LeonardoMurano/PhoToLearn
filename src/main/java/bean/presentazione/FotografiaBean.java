package bean.presentazione;

import java.io.File;

public class FotografiaBean extends FileBean{

    String nome;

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
