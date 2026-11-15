package it.polito.po.compare;

import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoFisico;

public class PesoComparator implements Comparator <Prodotto>{

    @Override
    public int compare(Prodotto a, Prodotto b) {
        double pesoA = 0;
        double pesoB = 0;
        if (a instanceof ProdottoFisico){
            pesoA = ((ProdottoFisico)a).getPesoGrammi();
        }
        if (b instanceof ProdottoFisico){
            pesoB = ((ProdottoFisico)b).getPesoGrammi();
        }
        
        if (pesoA == pesoB){
            return a.confrontaNome(b);
        }
        else if (pesoA > pesoB){
            return 1;
        }
        else{
            return -1;
        }
    }

}
