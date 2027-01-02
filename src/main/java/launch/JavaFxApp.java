package launch;

import context.ApplicationContext;
import controller.session.SessionController;
import javafx.application.Application;
import javafx.stage.Stage;
import ui.javafx.GuiManager;
import ui.javafx.Navigator;
import ui.javafx.guicontroller.incommonguicontroller.AuthenticationGuiController;

public class JavaFxApp extends Application {

    private GuiManager guiManager;
    private Navigator navigator;

    @Override
    public void start(Stage stage) {

        // 1 - Configurazione della finestra
        stage.setTitle("PhoToLearn");

        // 2 - Inizializzazione della gestione grafica
        guiManager = new GuiManager(stage);

        // 3 - Inizializzazione della navigazione

        SessionController sessionController = ApplicationContext.getInstance().getSessionController();

        navigator = new Navigator(
                guiManager,
                sessionController
        );

        AuthenticationGuiController authenticationController =
                new AuthenticationGuiController(
                        sessionController,
                        navigator
                );

        navigator.start(authenticationController);

        // 4 - Visualizzazione della finestra
        stage.setMaximized(true);
        stage.show();
    }
}
