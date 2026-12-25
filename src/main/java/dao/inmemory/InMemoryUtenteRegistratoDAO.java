package dao.inmemory;

import dao.interfacce.UtenteRegistratoDAO;
import dao.interfacce.inmemory.InMemoryFotografoAmatorialeDAOPersistence;
import dao.interfacce.inmemory.InMemoryFotografoProfessionistaDAOPersistence;
import dao.interfacce.inmemory.InMemoryUtenteRegistratoDAOPersistence;

import java.util.Objects;

public class InMemoryUtenteRegistratoDAO implements UtenteRegistratoDAO, InMemoryUtenteRegistratoDAOPersistence {

    private final InMemoryFotografoAmatorialeDAOPersistence fotografoAmatorialeDAO;
    private final InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAO;


    public InMemoryUtenteRegistratoDAO(
            InMemoryFotografoAmatorialeDAOPersistence fotografoAmatorialeDAO,
            InMemoryFotografoProfessionistaDAOPersistence fotografoProfessionistaDAO) {

        this.fotografoAmatorialeDAO = Objects.requireNonNull(fotografoAmatorialeDAO);
        this.fotografoProfessionistaDAO = Objects.requireNonNull(fotografoProfessionistaDAO);
    }


    @Override
    public boolean existsByEmail(String email) {

        return fotografoAmatorialeDAO.existsByEmail(email)
                || fotografoProfessionistaDAO.existsByEmail(email);
    }
}
