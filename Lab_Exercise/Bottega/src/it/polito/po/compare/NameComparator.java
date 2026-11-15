package it.polito.po.compare;

import it.polito.po.model.Prodotto;

public class NameComparator implements Comparator<Prodotto>{

    @Override
    public int compare(Prodotto a, Prodotto b) {
        return a.confrontaNome(b);
    }

}
