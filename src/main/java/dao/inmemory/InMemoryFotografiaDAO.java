package dao.inmemory;

import dao.interfacce.FotografiaDAO;
import dao.interfacce.inmemory.InMemoryDatiExifFotografiaDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografiaDAOPersistence;
import model.DatiExifFotografia;
import model.Fotografia;
import model.FotografoProfessionista;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class InMemoryFotografiaDAO implements
        FotografiaDAO,
        InMemoryFotografiaDAOPersistence {

    private final InMemoryDatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence;


    // Archivio delle fotografie, indicizzate per ID (attributo fittizio)
    private final Map<Long, Fotografia> archivioFotografie = new LinkedHashMap<>();

    // Struttura dati che associa gli ID delle fotografie all'email del FotografoProfessionista da cui sono composte
    private final Map<String, List<Long>> fotografiePerFotografo = new LinkedHashMap<>();

    // Struttura dati che associa ogni copia di lavoro di Fotografia conosciuta dalla DAO al proprio ID
    private final IdentityHashMap<Fotografia, Long> identificativiFotografie = new IdentityHashMap<>();

    private long prossimoIdentificativo = 1;

    public InMemoryFotografiaDAO(
            InMemoryDatiExifFotografiaDAOPersistence datiExifFotografiaDAOPersistence
    ) {
        this.datiExifFotografiaDAOPersistence =
                Objects.requireNonNull(datiExifFotografiaDAOPersistence);
    }

    @Override
    public void registra(
            Fotografia fotografia,
            FotografoProfessionista fotografoProfessionista
    ) {
        Objects.requireNonNull(fotografia);
        Objects.requireNonNull(fotografoProfessionista);

        // 1 - Genere ID della fotografia e recupera email del FotografoProfessionista che la compone
        long idFotografia = generaIdentificativo();
        String emailFotografo = fotografoProfessionista.getEmail();

        // 2 - Crea una copia della Fotografia, destinata all'archiviazione
        Fotografia fotografiaArchiviata = copiaFotografia(fotografia);

        // 3 - Invoca la serializzazione di DatiExifFotografia composto da fotografia
        DatiExifFotografia datiExifFotografia =
                fotografia.getDatiExifFotografia();

        if (datiExifFotografia == null) {
            throw new IllegalStateException("DatiExifFotografia non può essere null");
        }
        datiExifFotografiaDAOPersistence.registra(
                datiExifFotografia,
                idFotografia
        );

        // 4 - Aggiunge all'archivio fotografiaArchiviata, associandole l'ID generato
        archivioFotografie.put(idFotografia, fotografiaArchiviata);

        // 5 - Associa fotografiaArchiviata al FotografoProfessionista che la compone
        fotografiePerFotografo
                .computeIfAbsent(emailFotografo, k -> new ArrayList<>())
                .add(idFotografia);

        // 6 - Associa l'ID generato alla copia di lavoro della fotografia archiviata
        identificativiFotografie.put(fotografia, idFotografia);

        // 7 - Incrementa il valore del prossimo identificativo da generare
        prossimoIdentificativo++;
    }

    @Override
    public void aggiorna(
            Fotografia fotografia,
            String nuovoLuogo,
            String nuovaDescrizione
    ) {
        Objects.requireNonNull(fotografia);

        // 1 - Recupera l'ID associato alla copia di lavoro della fotografia da aggiornare
        long idFotografia = recuperaIdentificativo(fotografia);

        // 2 - Recupera l'istanza archiviata di Fotografia associata all'ID
        Fotografia fotografiaArchiviata =
                recuperaFotografiaArchiviata(idFotografia);

        // 3 - Aggiorna l'istanza archiviata
        fotografiaArchiviata.setLuogoScatto(nuovoLuogo);
        fotografiaArchiviata.setDescrizione(nuovaDescrizione);
    }

    @Override
    public void elimina(Fotografia fotografia) {

        Objects.requireNonNull(fotografia);

        // 1 - Recupera l'ID associato alla copia di lavoro della fotografia da aggiornare
        long idFotografia = recuperaIdentificativo(fotografia);

        // 2 - Verifica se esiste un'istanza archiviata di Fotografia associata all'ID
        recuperaFotografiaArchiviata(idFotografia);

        // 3 - Elimina l'istanza di DatiExifFotografia associata all'ID recuperato
        datiExifFotografiaDAOPersistence.elimina(idFotografia);

        // 4 - Rimuove l'istanza di Fotografia associata all'ID recuperato dall'archivio
        archivioFotografie.remove(idFotografia);

        // 5 - Rimuove l'associazione tra l'ID della Fotografia rimossa e il FotografoProfessionista che la componeva
        fotografiePerFotografo.values().forEach(
                identificativi -> identificativi.remove(idFotografia)
        );

        // 6 - Se il FotografoProfessionista per il quale è stato rimossa l'associazione
        //     non possiede ulteriori associazioni, rimuovi la sua entry dalla cache fotografiePerFotografo
        fotografiePerFotografo.values().removeIf(List::isEmpty);

        // 7 - Rimuove le associazioni tra le copie di lavoro della Fotografia rimossa e il suo ID
        identificativiFotografie.entrySet().removeIf(
                entry -> entry.getValue().equals(idFotografia)
        );
    }

    @Override
    public List<Fotografia> findByFotografo(String email) {

        Objects.requireNonNull(email);

        if (email.isBlank()) {
            throw new IllegalArgumentException(
                    "L'email del fotografo non può essere vuota."
            );
        }

        // 1 - Recupera la lista di ID delle fotografie associate al FotografoProfessionista
        List<Long> identificativi =
                fotografiePerFotografo.get(email);

        if (identificativi == null) {
            return List.of();
        }

        List<Fotografia> fotografieLavoro = new ArrayList<>();

        for (Long idFotografia : identificativi) {

            // 2 - Recupera la Fotografia i-esima archiviata e composta da FotografoProfessionista
            Fotografia fotografiaArchiviata =
                    recuperaFotografiaArchiviata(idFotografia);

            // 3 - Crea copia di lavoro della Fotografia i-esima archiviata e composta da FotografoProfessionista
            Fotografia fotografiaLavoro =
                    copiaFotografia(fotografiaArchiviata);

            // 4 - Recupera copia di lavoro di DatiExifFotografia composta dalla Fotografia i-esimo
            DatiExifFotografia datiExifFotografia =
                    datiExifFotografiaDAOPersistence.findByFotografia(
                            idFotografia
                    );

            if (datiExifFotografia == null) {
                throw new IllegalStateException("DatiExifFotografia non può essere null");
            }
            fotografiaLavoro.setDatiExifFotografia(
                    datiExifFotografia.getData(),
                    datiExifFotografia.getOrario(),
                    datiExifFotografia.getModelloFotocamera(),
                    datiExifFotografia.getDiaframma(),
                    datiExifFotografia.getTempoPosa(),
                    datiExifFotografia.getIso(),
                    datiExifFotografia.getOrientamento()
            );

            // 5 - Aggiunge associazione tra copia di lavoro della Fotografia i-esima in archivio
            //     e l'ID associato alla Fotografia i-esima in archivio
            identificativiFotografie.put(
                    fotografiaLavoro,
                    idFotografia
            );

            // 6 - Aggiunge la copia di lavoro alla lista di Fotografia da restituire come risultato
            fotografieLavoro.add(fotografiaLavoro);
        }

        return fotografieLavoro;
    }

    private long generaIdentificativo() {
        if (prossimoIdentificativo == Long.MAX_VALUE) {
            throw new IllegalStateException(
                    "Non è possibile generare ulteriori identificativi per le fotografie."
            );
        }

        return prossimoIdentificativo;
    }

    private long recuperaIdentificativo(Fotografia fotografia) {

        Long idFotografia = identificativiFotografie.get(fotografia);

        if (idFotografia == null) {
            throw new IllegalArgumentException(
                    "La fotografia indicata non è presente nell'archivio."
            );
        }

        return idFotografia;
    }

    private Fotografia recuperaFotografiaArchiviata(long idFotografia) {
        Fotografia fotografia = archivioFotografie.get(idFotografia);

        if (fotografia == null) {
            throw new IllegalStateException(
                    "Non esiste una fotografia associata all'identificativo indicato."
            );
        }

        return fotografia;
    }

    private Fotografia copiaFotografia(Fotografia originale) {

        Objects.requireNonNull(originale);

        return new Fotografia(
                originale.getNome(),
                originale.getContenuto(),
                originale.getLuogoScatto(),
                originale.getDescrizioneFotografia()
        );
    }
}
