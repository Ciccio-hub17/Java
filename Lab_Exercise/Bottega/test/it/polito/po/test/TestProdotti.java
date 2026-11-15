package it.polito.po.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.model.Abbonamento;
import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoAssicurato;
import it.polito.po.model.ProdottoDigitale;
import it.polito.po.model.ProdottoFisico;
import it.polito.po.model.Spedibile;

class TestProdotti {

    // ---- prezzo lordo: base + IVA della famiglia + extra ----

    @Test
    void prezzoLordoFisicoConSpedizioneMinima() throws ArgomentoNonValidoException {
        // 25 + 22% = 30.50; spedizione 500*0.002 + 1000*0.0001 = 1.10 -> soglia 3.50
        Prodotto p = new ProdottoFisico("P001", "Libro", 25.0, 500, 1000);
        assertEquals(34.00, p.getPrezzoLordo());
    }

    @Test
    void prezzoLordoFisicoConSpedizioneCalcolata() throws ArgomentoNonValidoException {
        // 1299 + 22% = 1584.78; spedizione 2500*0.002 + 3500*0.0001 = 5.35
        Prodotto p = new ProdottoFisico("P002", "Laptop", 1299.0, 2500, 3500);
        assertEquals(1590.13, p.getPrezzoLordo());
    }

    @Test
    void prezzoLordoAssicuratoAggiungeAssicurazione() throws ArgomentoNonValidoException {
        // 1599 + 22% = 1950.78; spedizione 2.00 -> 3.50; assicurazione 10% di 1600 = 160
        Prodotto p = new ProdottoAssicurato("P003", "Fotocamera reflex", 1599.0, 900, 2000, 1600.0);
        assertEquals(2114.28, p.getPrezzoLordo());
    }

    @Test
    void prezzoLordoDigitale() throws ArgomentoNonValidoException {
        Prodotto p = new ProdottoDigitale("D001", "Ebook", 15.0, 3);
        assertEquals(16.50, p.getPrezzoLordo());
    }

    @Test
    void prezzoLordoAbbonamento() throws ArgomentoNonValidoException {
        // 9.99 + 4% = 10.3896 -> 10.39
        Prodotto p = new Abbonamento("A001", "Abbonamento mensile", 9.99, 6);
        assertEquals(10.39, p.getPrezzoLordo());
    }

    @Test
    void prezzoBaseZero() throws ArgomentoNonValidoException {
        assertEquals(3.50, new ProdottoFisico("P", "Gratis", 0.0, 0, 0).getPrezzoLordo());
        assertEquals(0.0, new ProdottoDigitale("D", "Gratis", 0.0, 0).getPrezzoLordo());
    }

    // ---- Spedibile ----

    @Test
    void costoSpedizione() throws ArgomentoNonValidoException {
        ProdottoFisico leggero = new ProdottoFisico("P1", "Leggero", 1.0, 100, 100);
        assertEquals(3.50, leggero.calcolaCostoSpedizione());
        ProdottoFisico pesante = new ProdottoFisico("P2", "Pesante", 1.0, 10000, 50000);
        assertEquals(25.00, pesante.calcolaCostoSpedizione());
    }

    @Test
    void assicurazione() {
        assertEquals(0.0, Spedibile.assicurazione(0.0));
        assertEquals(0.0, Spedibile.assicurazione(-5.0));
        assertEquals(160.0, Spedibile.assicurazione(1600.0));
        assertEquals(0.13, Spedibile.assicurazione(1.25));
    }

    @Test
    void fisicoImplementaSpedibile() throws ArgomentoNonValidoException {
        assertInstanceOf(Spedibile.class, new ProdottoFisico("P", "N", 1.0, 1, 1));
        assertInstanceOf(ProdottoFisico.class, new ProdottoAssicurato("P", "N", 1.0, 1, 1, 1.0));
    }

    // ---- getter ----

    @Test
    void getter() throws ArgomentoNonValidoException {
        ProdottoAssicurato pa = new ProdottoAssicurato("P003", "Fotocamera", 1599.0, 900, 2000, 1600.0);
        assertEquals("P003", pa.getId());
        assertEquals("Fotocamera", pa.getNome());
        assertEquals(1599.0, pa.getPrezzoBase());
        assertEquals(900, pa.getPesoGrammi());
        assertEquals(2000, pa.getVolumeCm3());
        assertEquals(1600.0, pa.getValoreDichiarato());
        assertEquals(3, new ProdottoDigitale("D", "E", 1.0, 3).getDimensioneMB());
        assertEquals(6, new Abbonamento("A", "M", 1.0, 6).getDurataMesi());
    }

    // ---- identità sul codice ----

    @Test
    void equalsEHashCodeSulCodice() throws ArgomentoNonValidoException {
        Prodotto a = new ProdottoFisico("P001", "Libro", 25.0, 500, 1000);
        Prodotto b = new ProdottoDigitale("P001", "Altro nome", 99.0, 1);
        Prodotto c = new ProdottoFisico("P002", "Libro", 25.0, 500, 1000);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, null);
        assertNotEquals(a, "P001");
    }

    @Test
    void idMancanteVieneGenerato() throws ArgomentoNonValidoException {
        Prodotto senzaId = new ProdottoDigitale(null, "Ebook", 1.0, 1);
        Prodotto idVuoto = new ProdottoDigitale("", "Ebook", 1.0, 1);
        assertTrue(senzaId.getId().startsWith("GEN-"));
        assertTrue(idVuoto.getId().startsWith("GEN-"));
        assertNotEquals(senzaId, idVuoto);
    }

    // ---- toString ----

    @Test
    void toStringContieneIDatiDelTipo() throws ArgomentoNonValidoException {
        assertTrue(new ProdottoFisico("P001", "Libro", 25.0, 500, 1000).toString().contains("peso: 500g"));
        assertTrue(new ProdottoAssicurato("P003", "Reflex", 1.0, 1, 1, 1600.0).toString().contains("valore dichiarato: 1600.0"));
        assertTrue(new ProdottoDigitale("D001", "Ebook", 15.0, 3).toString().contains("dimensione=3 MB"));
        assertTrue(new Abbonamento("A001", "Mensile", 9.99, 6).toString().contains("Durata: 6 mesi"));
    }

    // ---- argomenti non validi -> ArgomentoNonValidoException (checked) ----

    @Test
    void argomentiNonValidi() {
        // la lambda di assertThrows può lanciare qualunque Throwable: non serve dichiarare nulla
        assertFalse(RuntimeException.class.isAssignableFrom(ArgomentoNonValidoException.class)); // checked
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoFisico("P", null, 1.0, 1, 1));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoFisico("P", "  ", 1.0, 1, 1));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoFisico("P", "N", null, 1, 1));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoFisico("P", "N", -0.01, 1, 1));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoFisico("P", "N", 1.0, -1, 1));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoFisico("P", "N", 1.0, 1, -1));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoAssicurato("P", "N", 1.0, 1, 1, null));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoAssicurato("P", "N", 1.0, 1, 1, -1.0));
        assertThrows(ArgomentoNonValidoException.class, () -> new ProdottoDigitale("D", "N", 1.0, -1));
        assertThrows(ArgomentoNonValidoException.class, () -> new Abbonamento("A", "N", 1.0, 0));
        assertThrows(ArgomentoNonValidoException.class, () -> new Abbonamento("A", "N", 1.0, -3));
    }

}
