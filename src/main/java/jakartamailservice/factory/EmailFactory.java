package jakartamailservice.factory;

import config.ConfigurationManager;
import jakartamailservice.builder.CorpoEmailBuilder;
import model.Email;

/** Classe con responsabilità di costruzione di nuovi oggetti Email:
 * applicazione del pattern singleton - può esistere al più una istanza di EmailFactory
 */
public class EmailFactory {

    private static EmailFactory instance;   /* riferimento all'unica istanza di EmailFactory */

    private final String mittente;

    //costruttore EmailFactory: private impedisce l'invocazione del costruttore da parte di oggetti di altre classi
    private EmailFactory() {
        ConfigurationManager configurationManager =
                ConfigurationManager.getInstance();

        this.mittente = configurationManager.getMailSMTPUsername();
    }

    //metodo che restituisce il riferimento all'unico oggetto di EmailFactory (se esiste, altrimenti lo crea)
    public static EmailFactory getInstance() {
        if (instance == null) {
            instance = new EmailFactory();
        }

        return instance;
    }


    public Email creaEmailVerifica(String destinatario, String token) {

        String oggetto = "Verifica del tuo indirizzo email - PhoToLearn";

        String corpo = new CorpoEmailBuilder()
                .aggiungiBenvenuto()
                .aggiungiCodiceVerifica(token)
                .aggiungiConclusione()
                .costruisci();

        return new Email(mittente, destinatario, oggetto, corpo);
    }
}
