package it.polito.po.sconti;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public class ScontoPercentuale implements Sconto{

    private final double percento;

    public ScontoPercentuale (Double percento)throws ArgomentoNonValidoException{
        if (percento < 0 || percento > 100){
            throw new ArgomentoNonValidoException("Sconto fuori dall'intervallo");
        }
        this.percento = percento; 
    }

    @Override
    public Double applica(Double importo) {
        double sconto = percento/100.0;
        double importoScontato = importo *(1.0-sconto);
        return Math.round(importoScontato*100.0)/100.0;
    }

}
