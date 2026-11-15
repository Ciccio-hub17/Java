package it.polito.po.sconti;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public class ScontoFisso implements Sconto{

    private final double valore;

    public ScontoFisso (Double valore)throws ArgomentoNonValidoException{
        if (valore < 0){
            throw new ArgomentoNonValidoException ("Valore < 0");
        }
        this.valore = valore;
    }

    @Override
    public Double applica(Double importo) {
        double importoScontato = importo - valore;
        if (importoScontato < 0){
            importoScontato = 0.0;
        }
        return Math.round (importoScontato*100.0)/100.0;
    }

}
