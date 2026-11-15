package it.polito.po.model;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public class ProdottoAssicurato  extends ProdottoFisico {

    private final Double valoreDichiarato;

    /**
     * @throws ArgomentoNonValidoException se gli argomenti di ProdottoFisico non sono validi
     *         o il valore dichiarato è assente o negativo
     */
    public ProdottoAssicurato(String id, String nome, Double prezzoBase, int pesoGrammi, int volumeCm3,
            Double valoreDichiarato) throws ArgomentoNonValidoException {
        super(id, nome, prezzoBase, pesoGrammi, volumeCm3);
        if (valoreDichiarato == null || valoreDichiarato < 0) {
            throw new ArgomentoNonValidoException("Il valore dichiarato non può essere negativo: " + valoreDichiarato);
        }
        this.valoreDichiarato = valoreDichiarato;
    }

    public Double getValoreDichiarato() {
        return valoreDichiarato;
    }

    @Override
    protected Double getExtraCosti() {
        Double base = super.getExtraCosti();
        Double assicurazione = Spedibile.assicurazione(valoreDichiarato);
        Double extra = base + assicurazione;
        return Math.round(extra * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return super.toString() + " valore dichiarato: " + valoreDichiarato + " euro";
    }

}
