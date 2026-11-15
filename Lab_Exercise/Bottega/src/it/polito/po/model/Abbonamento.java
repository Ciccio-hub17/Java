package it.polito.po.model;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public class Abbonamento extends Prodotto {

    private final int durataMesi;

    /**
     * @throws ArgomentoNonValidoException se nome o prezzo non sono validi, oppure la durata non è di almeno un mese
     */
    public Abbonamento(String id, String nome, Double prezzoBase, int durataMesi)
            throws ArgomentoNonValidoException {
        super(id, nome, prezzoBase);
        if (durataMesi <= 0) {
            throw new ArgomentoNonValidoException("La durata deve essere di almeno un mese: " + durataMesi);
        }
        this.durataMesi = durataMesi;
    }

    public int getDurataMesi() {
        return durataMesi;
    }

    @Override
    protected Double getAliquotaIva() {
        return 0.04;
    }

    @Override
    protected Double getExtraCosti() {
        return 0.0;
    }

    @Override
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append(super.toString());
        sb.append(" - Durata: " + durataMesi + " mesi");
        return sb.toString();
    }
    
}
