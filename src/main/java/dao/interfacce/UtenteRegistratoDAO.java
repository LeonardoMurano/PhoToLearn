package dao.interfacce;

public interface UtenteRegistratoDAO {

    //operazione che verifica l'esistenza di un'entity serializzata con una determinata email
    public boolean existsByEmail(String email);
}
