package it.polito.po.compare;

import it.polito.po.model.Prodotto;

public class PrezzoComparator implements Comparator <Prodotto>{

    @Override
    public int compare(Prodotto a, Prodotto b) {
        if (a.getPrezzoLordo() == b.getPrezzoLordo()){
            return a.confrontaNome(b);
        }
        if (a.getPrezzoLordo() > b.getPrezzoLordo()){
            return 1;
        }
        return -1;
    }

}
