package ui.javafx.view.fotografoprofessionistaguiview;

import java.util.Arrays;
import java.util.Objects;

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

    /**
     *  L'override di contenuto è necessario in quanto i metodi generati automaticamente
     *  non restituiscono una copia dell'array contenuto: in questo modo,
     *  modifiche apportate alla copia non hanno side effect sull'originale.
     *  L'override di equals() e hashCode() sono necessari in quanto i metodi generati automaticamente
     *  non confrontano il contenuto dell'array, ma il suo riferimento.
     *  L'override di toString() è necessario per evitare che a essere stampata sia la sequenza
     *  di tutti i bytes che compongono byte[].
     */

    @Override
    public byte[] contenuto() {
        return contenuto.clone();
    }


    @Override
    public boolean equals(Object oggetto) {

        if (this == oggetto) {
            return true;
        }

        if (!(oggetto instanceof FotografiaViewData altro)) {
            return false;
        }

        return Objects.equals(nome, altro.nome)
                && Arrays.equals(contenuto, altro.contenuto)
                && Objects.equals(luogo, altro.luogo)
                && Objects.equals(descrizione, altro.descrizione)
                && Objects.equals(data, altro.data)
                && Objects.equals(orario, altro.orario)
                && Objects.equals(modelloFotocamera, altro.modelloFotocamera)
                && Objects.equals(diaframma, altro.diaframma)
                && Objects.equals(tempoPosa, altro.tempoPosa)
                && Objects.equals(iso, altro.iso)
                && Objects.equals(orientamento, altro.orientamento);
    }

    @Override
    public int hashCode() {
        int risultato = Objects.hash(
                nome,
                luogo,
                descrizione,
                data,
                orario,
                modelloFotocamera,
                diaframma,
                tempoPosa,
                iso,
                orientamento
        );

        return 31 * risultato + Arrays.hashCode(contenuto);
    }

    @Override
    public String toString() {
        return "FotografiaViewData["
                + "nome=" + nome
                + ", contenuto.length=" + contenuto.length
                + ", luogo=" + luogo
                + ", descrizione=" + descrizione
                + ", data=" + data
                + ", orario=" + orario
                + ", modelloFotocamera=" + modelloFotocamera
                + ", diaframma=" + diaframma
                + ", tempoPosa=" + tempoPosa
                + ", iso=" + iso
                + ", orientamento=" + orientamento
                + "]";
    }
}
