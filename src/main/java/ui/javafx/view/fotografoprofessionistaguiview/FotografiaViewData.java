package ui.javafx.view.fotografoprofessionistaguiview;

public record FotografiaViewData(
        String nome,
        byte[] contenuto,
        String luogo,
        String descrizione,
        String data,
        String orario,
        String modelloFotocamera,
        String diaframma,
        String tempoPosa,
        String iso,
        Integer orientamento
) {
    public FotografiaViewData {
        contenuto = contenuto.clone();
    }

    @Override
    public byte[] contenuto() {
        return contenuto.clone();
    }
}
