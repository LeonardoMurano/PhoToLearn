package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FotografoAmatoriale extends UtenteRegistrato{

    private final List<FotografoProfessionista> listaFotProNotificheAttive;

    //costruttore FotografoAmatoriale con listaFotProNotificheAttive vuota
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali
    ){
        this(nome, cognome, email, dataNascita, credenziali, new ArrayList<>());
    }

    // Costruttore FotografoAmatoriale con listaFotProNotificheAttive presente
    public FotografoAmatoriale(
            String nome,
            String cognome,
            String email,
            LocalDate dataNascita,
            Credenziali credenziali,
            List<FotografoProfessionista> listaFotProNotificheAttive
    ){
        super(nome, cognome, email, dataNascita, credenziali);

        if(listaFotProNotificheAttive == null){
            this.listaFotProNotificheAttive = new ArrayList<>();
        } else {
            this.listaFotProNotificheAttive = new ArrayList<>(listaFotProNotificheAttive);
        }
    }



    public List<FotografoProfessionista> getListaFotProNotificheAttive(){
        return new ArrayList<>(listaFotProNotificheAttive);
    }


    public boolean haNotificheAttiveVerso(
            String emailFotografoProfessionista
    ) {

        Objects.requireNonNull(emailFotografoProfessionista);

        // Verifica se emailFotografoProfessionista matcha con almeno un elemento di listaFotProNotificheAttive
        // Restituisce true in caso affermativo, false altrimenti
        return listaFotProNotificheAttive.stream()
                .anyMatch(fotografoInLista -> fotografoInLista.getEmail()
                        .equals(emailFotografoProfessionista)
                );
    }


    public void attivaNotificheVerso(
            FotografoProfessionista fotografoProfessionista
    ) {
        Objects.requireNonNull(fotografoProfessionista);

        if (!haNotificheAttiveVerso(fotografoProfessionista.getEmail())) {
            listaFotProNotificheAttive.add(fotografoProfessionista);
        }
    }


    public void disattivaNotificheVerso(
            String emailFotografoProfessionista
    ) {
        Objects.requireNonNull(emailFotografoProfessionista);

        listaFotProNotificheAttive.removeIf(
                fotografoInLista -> fotografoInLista.getEmail()
                        .equals(emailFotografoProfessionista)
        );
    }
}
