package it.polito.po.model;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public class ProdottoDigitale extends Prodotto {

    private final int dimensioneMB;

    /**
     * @throws ArgomentoNonValidoException se nome o prezzo non sono validi, oppure la dimensione è negativa
     */
    public ProdottoDigitale(String id, String nome, Double prezzoBase, int dimensioneMB)
            throws ArgomentoNonValidoException {
        super(id, nome, prezzoBase);
        if (dimensioneMB < 0) {
            throw new ArgomentoNonValidoException("La dimensione non può essere negativa: " + dimensioneMB);
        }
        this.dimensioneMB = dimensioneMB;
    }

    public int getDimensioneMB() {
        return dimensioneMB;
    }

    @Override
    protected Double getAliquotaIva() {
        return 0.10;
    }

    @Override
    protected Double getExtraCosti() {
        return 0.0;
    }

    @Override
    public String toString() {
        return super.toString() + " - dimensione=" + dimensioneMB + " MB";
    }

}
