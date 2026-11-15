package it.polito.po.model;

import it.polito.po.exceptions.ArgomentoNonValidoException;

public abstract class Prodotto {
    private final String id;
    protected String nome;
    protected Double prezzoBase;

    /**
     * @throws ArgomentoNonValidoException se il nome è vuoto o il prezzo è assente o negativo.
     *         È un'eccezione checked: chi costruisce un prodotto deve gestirla o dichiararla,
     *         così il compilatore ricorda che la validazione può fallire.
     */
    protected Prodotto(String id, String nome, Double prezzoBase) throws ArgomentoNonValidoException {
        // un prodotto DEVE avere un id, se non fornito ne viene generato uno
        String fallbackID = "GEN-" + System.nanoTime();
        if (id == null || id.isEmpty()) {
            id = fallbackID;
        }
        if (nome == null || nome.isBlank()) {
            throw new ArgomentoNonValidoException("Il nome del prodotto non può essere vuoto");
        }
        if (prezzoBase == null || prezzoBase < 0) {
            throw new ArgomentoNonValidoException("Il prezzo base non può essere negativo: " + prezzoBase);
        }

        this.id = id;
        this.nome = nome;
        this.prezzoBase = prezzoBase;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Double getPrezzoBase() {
        return prezzoBase;
    }
    //METODO ABSTRACT NON DEFINITO
    protected abstract Double getAliquotaIva();
    //METODO ABSTRACT NON DEFINITO
    protected abstract Double getExtraCosti();

    public final Double getPrezzoLordo() {
        Double iva = prezzoBase * getAliquotaIva();
        Double extra = getExtraCosti();
        if (extra == null)  {
            extra = 0.0;
        }
        Double prezzoLordo = prezzoBase + iva + extra;
        return Math.round(prezzoLordo * 100.0) / 100.0;
    }

    /**
     * Confronto alfabetico per nome, senza distinguere maiuscole e minuscole.
     * Ha la "forma" (Prodotto, Prodotto) -> int se letto come metodo non legato,
     * quindi Prodotto::confrontaNome può essere usato come Comparator<Prodotto>.
     */
    public int confrontaNome(Prodotto altro) {
        return this.nome.compareToIgnoreCase(altro.nome);
    }

    @Override
    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof Prodotto p) {
            return this.id.equals(p.id);
        } else {
            return false;
        }
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("Prodotto: %s %s %.2f", id, nome, getPrezzoLordo());
    }

}
