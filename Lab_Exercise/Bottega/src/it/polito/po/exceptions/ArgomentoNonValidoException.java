package it.polito.po.exceptions;

/**
 * Sollevata (checked) quando a un costruttore o a un metodo viene passato un
 * argomento fuori dominio: nome vuoto, prezzo negativo, percentuale fuori da
 * 0-100, prodotto null, codice assente dal catalogo, ...
 *
 * Essendo checked, chi chiama è obbligato a gestirla o a dichiararla con
 * throws: il compilatore ricorda che la validazione può fallire.
 */
public class ArgomentoNonValidoException extends Exception {

    public ArgomentoNonValidoException(String messaggio) {
        super(messaggio);
    }

}
