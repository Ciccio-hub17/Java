/*package it.polito.po.test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.polito.po.exceptions.ArgomentoNonValidoException;

import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoDigitale;
import it.polito.po.model.ProdottoFisico;

import it.polito.po.compare.PrezzoComparator;
import it.polito.po.compare.Sorter;
import it.polito.po.exceptions.CarrelloException;
import it.polito.po.exceptions.ProdottoDuplicatoException;
import it.polito.po.exceptions.ProdottoNonTrovatoException;
import it.polito.po.model.Carrello;

import it.polito.po.sconti.Sconto;
import it.polito.po.sconti.ScontoFisso;
import it.polito.po.sconti.ScontoPercentuale;

class TestCarrello {

    private Carrello carrello;
    private Prodotto laptop;
    private Prodotto ebook;

    // I costruttori lanciano un'eccezione checked: un inizializzatore di campo non può
    // dichiararla, quindi i prodotti di prova si creano qui.
    @BeforeEach
    void setUp() throws ArgomentoNonValidoException {
        carrello = new Carrello();
        laptop = new ProdottoFisico("P002", "Laptop", 1299.0, 2500, 3500);
        ebook = new ProdottoDigitale("D001", "Ebook", 15.0, 3);
    }

    @Test
    void carrelloVuoto() {
        assertEquals(0, carrello.getSize());
        assertTrue(carrello.getItems().isEmpty());
        assertEquals(0.0, carrello.getTotale());
    }

    @Test
    void aggiungiERimuovi() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(laptop);
        carrello.aggiungi(ebook);
        assertEquals(2, carrello.getSize());
        assertSame(laptop, carrello.getItem(0));
        assertSame(ebook, carrello.getItem(1));
        carrello.rimuovi(laptop);
        assertEquals(1, carrello.getSize());
        assertSame(ebook, carrello.getItem(0));
    }

    @Test
    void totale() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(laptop);
        carrello.aggiungi(ebook);
        assertEquals(1606.63, carrello.getTotale());
    }

    @Test
    void duplicatoSollevaEccezione() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(laptop);
        Prodotto stessoCodice = new ProdottoDigitale("P002", "Altro", 1.0, 1);
        ProdottoDuplicatoException e = assertThrows(ProdottoDuplicatoException.class,
                () -> carrello.aggiungi(stessoCodice));
        assertSame(stessoCodice, e.getProdotto());
        assertTrue(e.getMessage().contains("P002"));
        assertEquals(1, carrello.getSize());
    }

    @Test
    void rimuoviAssenteSollevaEccezione() {
        ProdottoNonTrovatoException e = assertThrows(ProdottoNonTrovatoException.class,
                () -> carrello.rimuovi(ebook));
        assertSame(ebook, e.getProdotto());
    }

    @Test
    void rimuoviPerCodiceAncheSeIstanzaDiversa() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(laptop);
        carrello.rimuovi(new ProdottoDigitale("P002", "Altro", 1.0, 1));
        assertEquals(0, carrello.getSize());
    }

    @Test
    void eccezioniDelCarrelloHannoUnaBaseComune() {
        assertInstanceOf(CarrelloException.class, new ProdottoDuplicatoException(ebook));
        assertInstanceOf(CarrelloException.class, new ProdottoNonTrovatoException(ebook));
        assertInstanceOf(Exception.class, new ProdottoDuplicatoException(ebook)); // checked
        assertFalse(RuntimeException.class.isAssignableFrom(ProdottoDuplicatoException.class));
    }

    @Test
    void argomentiNonValidi() {
        assertThrows(ArgomentoNonValidoException.class, () -> carrello.aggiungi(null));
        assertThrows(ArgomentoNonValidoException.class, () -> carrello.rimuovi(null));
        assertEquals(0, carrello.getSize());
        assertThrows(IndexOutOfBoundsException.class, () -> carrello.getItem(0));
        assertThrows(IndexOutOfBoundsException.class, () -> carrello.getItem(-1));
    }

    @Test
    void getItemsNonModificabile() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(ebook);
        List<Prodotto> vista = carrello.getItems();
        assertThrows(UnsupportedOperationException.class, () -> vista.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> vista.add(laptop));
    }

    @Test
    void toListNonToccaIlCarrello() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(laptop);
        carrello.aggiungi(ebook);
        List<Prodotto> copia = carrello.toList();
        Sorter.ordina(copia, new PrezzoComparator());
        assertEquals(List.of(ebook, laptop), copia);
        assertEquals(List.of(laptop, ebook), carrello.getItems());
    }

    @Test
    void sconti() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(laptop);
        carrello.aggiungi(ebook);
        Sconto s10 = new ScontoPercentuale(10.0);
        Sconto s5 = new ScontoFisso(5.0);
        assertEquals(1445.97, carrello.totaleConSconto(s10));
        assertEquals(1601.63, carrello.totaleConSconto(s5));
        assertEquals(1440.97, carrello.totaleConSconti(s10, s5));
        // l'ordine conta: prima il fisso, poi il percentuale
        assertEquals(1441.47, carrello.totaleConSconti(s5, s10));
    }

    @Test
    void scontiNull() throws CarrelloException, ArgomentoNonValidoException {
        carrello.aggiungi(ebook);
        assertEquals(16.50, carrello.totaleConSconto(null));
        assertEquals(16.50, carrello.totaleConSconti(null, null));
        assertEquals(11.50, carrello.totaleConSconti(null, new ScontoFisso(5.0)));
    }

    @Test
    void salvaScontrino(@TempDir Path dir) throws CarrelloException, ArgomentoNonValidoException, IOException {
        carrello.aggiungi(laptop);
        carrello.aggiungi(ebook);
        Path file = dir.resolve("scontrino.txt");
        carrello.salvaScontrino(file);
        List<String> righe = Files.readAllLines(file);
        assertEquals(4, righe.size());
        assertTrue(righe.get(0).contains("Scontrino"));
        assertTrue(righe.get(1).startsWith("P002"));
        assertTrue(righe.get(2).startsWith("D001"));
        assertTrue(righe.get(3).startsWith("TOTALE"));
        assertTrue(righe.get(3).matches(".*1606[.,]63$"), righe.get(3)); // separatore decimale dipende dalla locale
    }

    @Test
    void salvaScontrinoInCartellaInesistente(@TempDir Path dir) {
        Path file = dir.resolve("non_esiste").resolve("scontrino.txt");
        assertThrows(IOException.class, () -> carrello.salvaScontrino(file));
    }

}
*/