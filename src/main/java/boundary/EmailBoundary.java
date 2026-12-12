package boundary;

import bean.presentazione.EmailBean;

/** Contratto di utilizzo del servizio esterno di posta elettronico
 *  consente di astrarre l'implementazione concreta del servizio
 */
public interface EmailBoundary {

    void trasmettiEmail(EmailBean emailBean);
}
