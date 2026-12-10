package model;

//enum contenente le possibili tematiche di fotografia
public enum Tematica {

    PAESAGGIO("paesaggi"),
    RITRATTO("ritratti"),
    ARCHITETTURA("architettura"),
    NATURA("natura"),
    STREET_PHOTOGRAPHY("street photography"),
    MACRO("macro"),
    ASTROFOTOGRAFIA("astrofotografia");

    // descrizione associata all'istanza dell'enum
    private final String descrizione;

    // costruttore invocato dalla JVM al caricamento in memoria per creare una istanza di ogni valore definito
    Tematica(String descrizione) {
        this.descrizione = descrizione;
    }

    // restituisce la descrizione dell'istanza di tematica su cui è invocato
    // continua a essere possibile ottenere il nome tecnico di un'istanza di Tematica invocandoci il metodo name()
    public String getDescrizione() {
        return descrizione;
    }
}
