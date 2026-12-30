package ui.javafx.guicontroller.incommonguicontroller;

import bean.presentazione.TipologiaProfiloBean;
import javafx.scene.Node;
import ui.javafx.GuiController;
import ui.javafx.Navigator;
import ui.javafx.view.incommonguiview.DashboardGuiView;

import java.util.Objects;

public class DashboardGuiController implements GuiController {

    private final Navigator navigator;
    private final DashboardGuiView view;

    public DashboardGuiController(Navigator navigator) {

        this.navigator = Objects.requireNonNull(navigator);
        this.view = new DashboardGuiView();
    }

    @Override
    public Node getView() {
        return view.getRoot();
    }

    @Override
    public void start() {

        // 1 - Recupero della tipologia del profilo autenticato
        TipologiaProfiloBean tipologiaProfilo =
                navigator.getSessionContext().getUserRoleBean();

        // 2 - Aggiornamento della dashboard
        view.mostraDashboard(tipologiaProfilo.getTipologia());
    }

    @Override
    public void stop() {
        // Nessuna operazione necessaria
    }
}
