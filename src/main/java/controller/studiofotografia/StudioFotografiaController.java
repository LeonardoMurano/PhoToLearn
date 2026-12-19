package controller.studiofotografia;

import bean.presentazione.ProfiloBean;
import bean.presentazione.ProfiloFotografoProfessionistaBean;
import context.ApplicationContext;
import dao.interfacce.fotografoprofessionista.FotografoProfessionistaDAO;
import model.FotografoProfessionista;
import model.Tematica;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StudioFotografiaController implements StudioFotografiaFotografoAmatoriale, StudioFotografiaFotografoProfessionista{

    private final FotografoProfessionistaDAO fotografoProfessionistaDAO;

    private final static int DIMENSIONE_PAGINA = 5;


    public StudioFotografiaController(){

        this.fotografoProfessionistaDAO = ApplicationContext
                .getInstance()
                .getDAOFactory()
                .getFotografoProfessionistaDAO();
    }


    @Override
     public List<ProfiloFotografoProfessionistaBean> recuperaListaFotografiProfessionisti(
             int numeroPagina
    ){
        // Invoca metodo DAO per la deserializzazione di una pagina di oggetti FotografoProfessionista
        List<FotografoProfessionista> fotografi =
                fotografoProfessionistaDAO.findPagina(
                        numeroPagina,
                        DIMENSIONE_PAGINA
                );

        // Costruisce lista di ProfiloFotografoProfessionistaBean (1 per ogni FotografoProfessionista deserializzato)
        List<ProfiloFotografoProfessionistaBean> risultati = new ArrayList<>();
        for (FotografoProfessionista fotografo : fotografi) {
            risultati.add(fotografoProfessionistaToBean(fotografo));
        }

        // Restituisce la lista di ProfiloFotografoProfessionistaBean
        return risultati;
    }


    private ProfiloFotografoProfessionistaBean fotografoProfessionistaToBean(FotografoProfessionista fotografo){

        ProfiloBean infoGenericheBean = new ProfiloBean(
                fotografo.getCredenziali().getUsername(),
                fotografo.getNome(),
                fotografo.getCognome(),
                fotografo.getDataNascita(),
                fotografo.getEmail(),
                fotografo.getCredenziali().getPassword()
        );

        return new ProfiloFotografoProfessionistaBean(
                infoGenericheBean,
                fotografo.getDescrizioneProfilo(),
                fotografo.getTematiche()
                        .stream()
                        .map(Tematica::getDescrizione)
                        .collect(Collectors.toSet())
        );
    }
}
