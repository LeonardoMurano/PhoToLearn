package ui.javafx;

import javafx.scene.Node;

public interface GuiController {

    /**
     * Restituisce il componente visuale radice della vista.
     */
    Node getView();

    /**
     * Invocato quando la vista diventa attiva.
     */
    void start();

    /**
     * Invocato quando la vista viene sostituita.
     */
    void stop();
}
