package dao.interfacce.messaggio;

import model.Conversazione;
import model.Messaggio;

public interface MessaggioDAO {

    void registra(Messaggio messaggio, Conversazione conversazione);
}
