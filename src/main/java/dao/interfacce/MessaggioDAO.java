package dao.interfacce;

import model.Conversazione;
import model.Messaggio;

public interface MessaggioDAO {

    void registra(Messaggio messaggio, Conversazione conversazione);
}
