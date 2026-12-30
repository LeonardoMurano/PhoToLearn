package ui.javafx.layout;

public enum AppSection {

    AUTHENTICATION("Autenticazione"),
    DASHBOARD("Dashboard"),
    PROFILE("Gestione profilo"),
    STUDY_PHOTOGRAPHY("Studio della fotografia");

    private final String titolo;

    AppSection(String titolo) {
        this.titolo = titolo;
    }

    public String getTitolo() {
        return titolo;
    }
}
