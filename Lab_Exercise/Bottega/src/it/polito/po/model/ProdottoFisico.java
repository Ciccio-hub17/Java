package it.polito.po.model;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public class ProdottoFisico extends Prodotto implements Spedibile {

    private final int pesoGrammi;
    private final int volumeCm3;

    /**
     * @throws ArgomentoNonValidoException se nome o prezzo non sono validi, oppure peso o volume sono negativi
     */
    public ProdottoFisico(String id, String nome, Double prezzoBase, int pesoGrammi, int volumeCm3)
            throws ArgomentoNonValidoException {
        super(id, nome, prezzoBase);
        if (pesoGrammi < 0) {
            throw new ArgomentoNonValidoException("Il peso non può essere negativo: " + pesoGrammi);
        }
        if (volumeCm3 < 0) {
            throw new ArgomentoNonValidoException("Il volume non può essere negativo: " + volumeCm3);
        }
        this.pesoGrammi = pesoGrammi;
        this.volumeCm3 = volumeCm3;
    }

    public int getPesoGrammi() {
        return pesoGrammi;
    }

    public int getVolumeCm3() {
        return volumeCm3;
    }

    @Override
    protected Double getAliquotaIva() {
        return 0.22;
    }

    @Override
    protected Double getExtraCosti() {
        return calcolaCostoSpedizione();
    }

    @Override
    public String toString() {
        return super.toString() + " peso: " + pesoGrammi + "g, volume: " + volumeCm3 + "cm3";
    }

}
