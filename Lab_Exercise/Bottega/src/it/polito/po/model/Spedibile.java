package it.polito.po.model;

public interface Spedibile {

    int getPesoGrammi();

    int getVolumeCm3(); 

    default Double calcolaCostoSpedizione() {
        Double costo = getPesoGrammi() * 0.002 + getVolumeCm3() * 0.0001;
        if (costo < 3.50) 
            costo = 3.50;
        else {
            costo = Math.round(costo * 100.0) / 100.0;      
        }
        return costo;
    }

    static Double assicurazione(Double valoreDichiato) {
        if (valoreDichiato <= 0) {
            return 0.0;
        } else {
            return Math.round((valoreDichiato*0.1) * 100.0) / 100.0;
        }
    }

}
