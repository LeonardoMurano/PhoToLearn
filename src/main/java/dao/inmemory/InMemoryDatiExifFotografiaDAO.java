package dao.inmemory;

import dao.interfacce.inmemory.InMemoryDatiExifFotografiaDAOPersistence;
import model.DatiExifFotografia;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class InMemoryDatiExifFotografiaDAO implements
        InMemoryDatiExifFotografiaDAOPersistence {

    private final Map<Long, DatiExifFotografia> archivioDatiExif =
            new LinkedHashMap<>();


    @Override
    public void registra(
            DatiExifFotografia datiExifFotografia,
            long idFotografia
    ) {
        Objects.requireNonNull(datiExifFotografia);
        validaIdentificativo(idFotografia);

        if (archivioDatiExif.containsKey(idFotografia)) {
            throw new IllegalArgumentException(
                    "Esistono già dati EXIF associati a questa fotografia."
            );
        }

        // Inserisce nell'archivio una copia di DatiExifFotografia, associandole idFotografia
        archivioDatiExif.put(
                idFotografia,
                copiaDatiExif(datiExifFotografia)
        );
    }

    @Override
    public DatiExifFotografia findByFotografia(long idFotografia) {

        validaIdentificativo(idFotografia);

        // Restituisce una copia di lavoro di DatiExifFotografia associata a idFotografia
        DatiExifFotografia datiExifArchiviati =
                archivioDatiExif.get(idFotografia);

        if (datiExifArchiviati == null) {
            return null;
        }

        return copiaDatiExif(datiExifArchiviati);
    }

    @Override
    public void elimina(long idFotografia) {

        validaIdentificativo(idFotografia);

        // Rimuove dall'archivio l'oggetto DatiExifFotografia associata a idFotografia
        archivioDatiExif.remove(idFotografia);
    }

    private void validaIdentificativo(long idFotografia) {
        if (idFotografia <= 0) {
            throw new IllegalArgumentException(
                    "L'identificativo della fotografia deve essere positivo."
            );
        }
    }

    private DatiExifFotografia copiaDatiExif(
            DatiExifFotografia originale
    ) {
        Objects.requireNonNull(originale);

        return new DatiExifFotografia(
                originale.getData(),
                originale.getOrario(),
                originale.getModelloFotocamera(),
                originale.getDiaframma(),
                originale.getTempoPosa(),
                originale.getIso(),
                originale.getOrientamento()
        );
    }
}
