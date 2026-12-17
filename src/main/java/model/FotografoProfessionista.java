package model;

import bean.dominio.InizializzazioneProfiloProfessionistaBean;
import exception.FotografiaException;

import java.time.LocalDate;
import java.util.*;

public class FotografoProfessionista extends UtenteRegistrato{

    private final String descrizioneProfilo;
    private final Set<Tematica> tematiche;
    private final List<Fotografia> fotografie;

    private static final int NUMERO_MASSIMO_FOTOGRAFIE = 25;


    //costruttore FotografoProfessionista con attributi specifici del fotografo professionista definiti
    public FotografoProfessionista(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali,
            InizializzazioneProfiloProfessionistaBean datiSpecificiFotPro) {

        super(nome, cognome, email, dataNascita, credenziali);

        validaDatiSpecifici(datiSpecificiFotPro);

        if(datiSpecificiFotPro.getDescrizioneProfilo() == null){
            this.descrizioneProfilo = "";
        } else {
            this.descrizioneProfilo = datiSpecificiFotPro.getDescrizioneProfilo();
        }

        this.tematiche = new HashSet<>(datiSpecificiFotPro.getTematiche());

        this.fotografie = new ArrayList<>(datiSpecificiFotPro.getFotografie());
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
            throw new FotografiaException("Hai raggiunto il numero massimo di fotografie consentite.");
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
        return new ArrayList<>(fotografie);
    }

    public static int getNumeroMassimoFotografie(){
        return NUMERO_MASSIMO_FOTOGRAFIE;
    }


    // metodo che restituisce un valore booleano in base a se FotografoProfessionista
    // può aggiungere ulteriori fotografie al proprio profilo
    public boolean haRaggiuntoNumeroMassimoFotografie() {
        return fotografie.size() >= NUMERO_MASSIMO_FOTOGRAFIE;
    }


    // metodo di aggiunta riferimento a Fotografia alla lista fotografie
    public void addFotografia(Fotografia fotografia) {
        validaAggiuntaFotografia(fotografia);
        fotografie.add(fotografia);
    }

    // metodo di rimozione riferimento a Fotografia dalla lista fotografie
    public void removeFotografia(int indice) {

        if (indice < 0 || indice >= fotografie.size()) {
            throw new IndexOutOfBoundsException(
                    "Indice della fotografia non valido."
            );
        }

        fotografie.remove(indice);
    }
}
