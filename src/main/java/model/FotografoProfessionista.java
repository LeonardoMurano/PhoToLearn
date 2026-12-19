package model;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import exception.FotografiaException;

import java.time.LocalDate;
import java.util.*;

public class FotografoProfessionista extends UtenteRegistrato{

    private final String descrizioneProfilo;
    private final Set<Tematica> tematiche;
    private final List<Fotografia> fotografie;

    // true: l'oggetto possiede fotografie composte; false: l'oggetto non possiede fotografie composte
    private boolean flagFotografieCaricate;

    private static final int NUMERO_MASSIMO_FOTOGRAFIE = 25;


    //costruttore FotografoProfessionista con attributi specifici del fotografo professionista definiti
    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali,
            InizializzazioneProfiloProfessionistaBean datiSpecificiFotPro
    ) {

        super(nome, cognome, email, dataNascita, credenziali);

        validaDatiSpecifici(datiSpecificiFotPro);

        if(datiSpecificiFotPro.getDescrizioneProfilo() == null){
            this.descrizioneProfilo = "";
        } else {
            this.descrizioneProfilo = datiSpecificiFotPro.getDescrizioneProfilo();
        }

        this.tematiche = new HashSet<>(datiSpecificiFotPro.getTematiche());

        this.fotografie = new ArrayList<>(datiSpecificiFotPro.getFotografie());

        this.flagFotografieCaricate = datiSpecificiFotPro.getFlagFotografie();
    }

    // Costruttore FotografoProfessionista con attributi specifici
    // del fotografo professionista definiti && Credenziali non definite
    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            InizializzazioneProfiloProfessionistaBean datiSpecifici
    ) {

        this(nome, cognome, email, dataNascita, null, datiSpecifici);
    }


    private static void validaDatiSpecifici(InizializzazioneProfiloProfessionistaBean datiSpecificiFotPro) {

        // verifica la validità del riferimento a InizializzazioneProfiloProfessionistaBean
        Objects.requireNonNull(
                datiSpecificiFotPro,
                "I dati specifici del fotografo professionista non possono essere null."
        );

        // verifica la validità della descrizione del profilo
        if (datiSpecificiFotPro.getDescrizioneProfilo() != null && datiSpecificiFotPro.getDescrizioneProfilo().length() > 250) {
            throw new IllegalArgumentException(
                    "La descrizione del profilo non può superare 250 caratteri."
            );
        }
    }


    public void validaAggiuntaFotografia(Fotografia fotografia) {

        Objects.requireNonNull(fotografia);

        if (haRaggiuntoNumeroMassimoFotografie()) {
            throw new IllegalStateException("Hai raggiunto il numero massimo di fotografie consentite.");
        }
    }


    public void verificaAccessoListaFotografie() {

        if(!getFlagFotografieCaricate()){
            throw new IllegalStateException(
                    "Stato della lista di fotografie diverso da quello richiesto: "
                            + getFlagFotografieCaricate()
            );
        }
    }



    // getter specifici di FotografoProfessionista

    public String getDescrizioneProfilo() {
        return descrizioneProfilo;
    }

    public Set<Tematica> getTematiche() {
        return new HashSet<>(tematiche);
    }

    public List<Fotografia> getFotografie(){

        verificaAccessoListaFotografie();

        return new ArrayList<>(fotografie);
    }

    public boolean getFlagFotografieCaricate() {
        return flagFotografieCaricate;
    }

    public static int getNumeroMassimoFotografie(){
        return NUMERO_MASSIMO_FOTOGRAFIE;
    }


    // metodo che restituisce un valore booleano in base a se FotografoProfessionista
    // può aggiungere ulteriori fotografie al proprio profilo
    public boolean haRaggiuntoNumeroMassimoFotografie() {

        verificaAccessoListaFotografie();

        return fotografie.size() >= NUMERO_MASSIMO_FOTOGRAFIE;
    }


    // metodo di aggiunta riferimento a Fotografia alla lista fotografie
    public void addFotografia(Fotografia fotografia) {
        validaAggiuntaFotografia(fotografia);
        fotografie.add(fotografia);
    }

    // metodo di rimozione riferimento a Fotografia dalla lista fotografie
    public void removeFotografia(int indice) {

        verificaAccessoListaFotografie();

        if (indice < 0 || indice >= fotografie.size()) {
            throw new IndexOutOfBoundsException(
                    "Indice della fotografia non valido."
            );
        }

        fotografie.remove(indice);
    }


    // metodo responsabile di aggiungere l'intera lista di Fotografie composte dal FotografoProfessionista
    public void caricaListaFotografie(List<Fotografia> fotografie) {

        Objects.requireNonNull(fotografie);

        if (getFlagFotografieCaricate()) {
            throw new IllegalStateException(
                    "Le fotografie del profilo sono già state caricate."
            );
        }

        if (fotografie.size() > getNumeroMassimoFotografie()) {
            throw new FotografiaException(
                    "Il numero di fotografie supera il limite consentito."
            );
        }

        for (Fotografia fotografia : fotografie) {
            Objects.requireNonNull(fotografia);
        }

        this.fotografie.addAll(fotografie);
        this.flagFotografieCaricate = true;
    }
}
