package it.polito.po.exceptions;

import it.polito.po.model.Prodotto;

public class ProdottoNonTrovatoException extends CarrelloException{
    
    public ProdottoNonTrovatoException (String e, Prodotto p){
        super (e, p);
    }

    public ProdottoNonTrovatoException (){
        super ();
    }
}
