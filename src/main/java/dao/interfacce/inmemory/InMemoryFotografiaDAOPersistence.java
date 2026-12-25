package dao.interfacce.inmemory;

import model.Fotografia;

import java.util.List;

public interface InMemoryFotografiaDAOPersistence {

    List<Fotografia> findByFotografo(String email);
}
