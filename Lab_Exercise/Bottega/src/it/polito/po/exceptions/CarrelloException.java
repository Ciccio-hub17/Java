package it.polito.po.exceptions;

import it.polito.po.model.Prodotto;

public abstract class CarrelloException extends Exception{
    private Prodotto p;

    public CarrelloException (String e, Prodotto p){
        super (e);
        this.p = p;
    }
    public CarrelloException (){
        super ();
    }

    public Prodotto getProdotto (){
        return p;
    }
}
