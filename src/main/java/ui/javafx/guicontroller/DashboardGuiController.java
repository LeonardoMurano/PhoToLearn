package ui.javafx.guicontroller;

import controller.session.SessionController;
import javafx.scene.Node;
import ui.javafx.GuiController;
import ui.javafx.Navigator;
import ui.javafx.view.DashboardGuiView;

import java.util.Objects;

public class DashboardGuiController implements GuiController {

    private final SessionController sessionController;
    private final Navigator navigator;

    private final DashboardGuiView view;

    public DashboardGuiController(
            SessionController sessionController,
            Navigator navigator
    ) {
        this.sessionController = Objects.requireNonNull(sessionController);
        this.navigator = Objects.requireNonNull(navigator);

        this.view = new DashboardGuiView();
    }

    @Override
    public Node getView() {
        return null;
    }

    @Override
    public void start() {

    }

    @Override
    public void stop() {

    }
}
