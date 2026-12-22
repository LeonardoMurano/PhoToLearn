package bean.presentazione;

import java.time.LocalDateTime;

public class MessaggioBean extends NuovoMessaggioBean {

    private final int numeroMessaggio;
    private final String usernameMittente;
    private final TipologiaProfiloBean tipologiaMittente;
    private final LocalDateTime dataOrarioInvio;


    public MessaggioBean(
            int numeroMessaggio,
            String usernameMittente,
            TipologiaProfiloBean tipologiaMittente,
            String contenuto,
            LocalDateTime dataInvio
    ) {
        super(contenuto);
        this.numeroMessaggio = numeroMessaggio;
        this.usernameMittente = usernameMittente;
        this.tipologiaMittente = tipologiaMittente;
        this.dataOrarioInvio = dataInvio;
    }


    public int getNumeroMessaggio() {
        return numeroMessaggio;
    }

    public String getUsernameMittente() {
        return usernameMittente;
    }

    public TipologiaProfiloBean getTipologiaMittente() {
        return tipologiaMittente;
    }

    public LocalDateTime getDataOrarioInvio() {
        return dataOrarioInvio;
    }
}

