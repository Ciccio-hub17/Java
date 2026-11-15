package it.polito.po.exceptions;

/**
 * Sollevata quando il file del catalogo non può essere letto o contiene
 * righe non valide. Se il problema nasce da una riga specifica, il numero
 * di riga (a partire da 1) è disponibile tramite getRiga(); altrimenti vale -1.
 */
public class CatalogoException extends Exception {

    private final int riga;

    public CatalogoException(String messaggio, Throwable causa) {
        super(messaggio, causa);
        this.riga = -1;
    }

    public CatalogoException(int riga, String messaggio) {
        super("Riga " + riga + ": " + messaggio);
        this.riga = riga;
    }

    public CatalogoException(int riga, String messaggio, Throwable causa) {
        super("Riga " + riga + ": " + messaggio, causa);
        this.riga = riga;
    }

    public int getRiga() {
        return riga;
    }

}
