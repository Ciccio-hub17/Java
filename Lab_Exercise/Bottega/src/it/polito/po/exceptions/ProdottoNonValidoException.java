package it.polito.po.exceptions;

import it.polito.po.model.Prodotto;

public class ProdottoNonValidoException extends CarrelloException{

    public ProdottoNonValidoException (String meString, Prodotto p){
        super (meString, p);
    }

    public ProdottoNonValidoException (){
        super ();
    }
}
