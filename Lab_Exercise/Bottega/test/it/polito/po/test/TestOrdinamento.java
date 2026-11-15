/*package it.polito.po.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.polito.po.compare.Comparator;
import it.polito.po.compare.NameComparator;
import it.polito.po.compare.PesoComparator;
import it.polito.po.compare.PrezzoComparator;
import it.polito.po.compare.Sorter;
import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.model.Abbonamento;
import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoAssicurato;
import it.polito.po.model.ProdottoDigitale;
import it.polito.po.model.ProdottoFisico;

class TestOrdinamento {

    private Prodotto libro;
    private Prodotto ebook;
    private Prodotto abbonamento;
    private Prodotto laptop;
    private Prodotto reflex;

    // I costruttori lanciano un'eccezione checked: un inizializzatore di campo non può
    // dichiararla, quindi i prodotti di prova si creano qui.
    @BeforeEach
    void setUp() throws ArgomentoNonValidoException {
        libro = new ProdottoFisico("P001", "Libro", 25.0, 500, 1000);
        ebook = new ProdottoDigitale("D001", "Ebook", 15.0, 3);
        abbonamento = new Abbonamento("A001", "Abbonamento mensile", 9.99, 6);
        laptop = new ProdottoFisico("P002", "Laptop", 1299.0, 2500, 3500);
        reflex = new ProdottoAssicurato("P003", "Fotocamera reflex", 1599.0, 900, 2000, 1600.0);
    }

    private List<Prodotto> tutti() {
        return new ArrayList<>(List.of(laptop, ebook, reflex, libro, abbonamento));
    }

    private static List<String> ids(List<Prodotto> l) {
        return l.stream().map(Prodotto::getId).toList();
    }

    // ---- comparatori come classi ----

    @Test
    void nameComparator() throws ArgomentoNonValidoException {
        Comparator<Prodotto> c = new NameComparator();
        assertTrue(c.compare(abbonamento, ebook) < 0);
        assertTrue(c.compare(laptop, ebook) > 0);
        assertEquals(0, c.compare(libro, new ProdottoDigitale("X", "libro", 1.0, 1))); // ignora maiuscole
    }

    @Test
    void prezzoComparator() throws ArgomentoNonValidoException {
        Comparator<Prodotto> c = new PrezzoComparator();
        assertTrue(c.compare(ebook, laptop) < 0);
        assertTrue(c.compare(reflex, laptop) > 0);
        // a parità di prezzo lordo decide il nome
        Prodotto a = new ProdottoDigitale("X1", "Alfa", 10.0, 1);
        Prodotto b = new ProdottoDigitale("X2", "Beta", 10.0, 1);
        assertTrue(c.compare(a, b) < 0);
    }

    @Test
    void pesoComparator() {
        Comparator<Prodotto> c = new PesoComparator();
        assertTrue(c.compare(reflex, laptop) < 0);
        assertTrue(c.compare(laptop, libro) > 0);
        // i non fisici pesano zero e tra loro contano per nome
        assertTrue(c.compare(ebook, libro) < 0);
        assertTrue(c.compare(abbonamento, ebook) < 0);
        assertEquals(0, PesoComparator.pesoDi(ebook));
        assertEquals(500, PesoComparator.pesoDi(libro));
    }

    // ---- le stesse regole in forma di classe anonima, lambda e method reference ----

    @Test
    void classeAnonimaLambdaEMethodReferenceSonoEquivalenti() {
        Comparator<Prodotto> classe = new NameComparator();
        Comparator<Prodotto> anonima = new Comparator<Prodotto>() {
            @Override
            public int compare(Prodotto a, Prodotto b) {
                return a.getNome().compareToIgnoreCase(b.getNome());
            }
        };
        Comparator<Prodotto> lambda = (a, b) -> a.getNome().compareToIgnoreCase(b.getNome());
        Comparator<Prodotto> ref = Prodotto::confrontaNome;

        List<String> atteso = List.of("A001", "D001", "P003", "P002", "P001");
        for (Comparator<Prodotto> c : List.of(classe, anonima, lambda, ref)) {
            List<Prodotto> l = tutti();
            Sorter.ordina(l, c);
            assertEquals(atteso, ids(l));
        }
    }

    @Test
    void lambdaConCriterioAdHoc() {
        List<Prodotto> l = tutti();
        Sorter.ordina(l, (a, b) -> a.getNome().length() - b.getNome().length());
        assertEquals(List.of("D001", "P001", "P002", "P003", "A001"), ids(l));
    }

    @Test
    void confrontaNome() throws ArgomentoNonValidoException {
        assertTrue(abbonamento.confrontaNome(ebook) < 0);
        assertTrue(ebook.confrontaNome(abbonamento) > 0);
        assertEquals(0, libro.confrontaNome(new ProdottoDigitale("X", "LIBRO", 1.0, 1)));
    }

    @Test
    void inverso() {
        Comparator<Prodotto> perPrezzo = new PrezzoComparator();
        Comparator<Prodotto> decrescente = perPrezzo.inverso();
        assertTrue(perPrezzo.compare(ebook, laptop) < 0);
        assertTrue(decrescente.compare(ebook, laptop) > 0);
        assertEquals(0, decrescente.compare(ebook, ebook));

        List<Prodotto> l = tutti();
        Sorter.ordina(l, decrescente);
        assertEquals(List.of("P003", "P002", "P001", "D001", "A001"), ids(l));
        Sorter.ordina(l, decrescente.inverso()); // l'inverso dell'inverso è l'ordine originale
        assertEquals(List.of("A001", "D001", "P001", "P002", "P003"), ids(l));
    }

    @Test
    void comparatoreRiutilizzatoSuListeDiverse() {
        Comparator<Prodotto> perPrezzo = new PrezzoComparator();
        List<Prodotto> a = tutti();
        List<Prodotto> b = new ArrayList<>(List.of(reflex, ebook));
        Sorter.ordina(a, perPrezzo);
        Sorter.ordina(b, perPrezzo);
        assertEquals(List.of("A001", "D001", "P001", "P002", "P003"), ids(a));
        assertEquals(List.of("D001", "P003"), ids(b));
    }

    // ---- Sorter ----

    @Test
    void ordinaPerNome() {
        List<Prodotto> l = tutti();
        Sorter.ordina(l, new NameComparator());
        assertEquals(List.of(abbonamento, ebook, reflex, laptop, libro), l);
    }

    @Test
    void ordinaPerPrezzo() {
        List<Prodotto> l = tutti();
        Sorter.ordina(l, new PrezzoComparator());
        assertEquals(List.of(abbonamento, ebook, libro, laptop, reflex), l);
    }

    @Test
    void ordinaPerPeso() {
        List<Prodotto> l = tutti();
        Sorter.ordina(l, new PesoComparator());
        assertEquals(List.of(abbonamento, ebook, libro, reflex, laptop), l);
    }

    @Test
    void sorterGenericoFunzionaSuAltriTipi() {
        List<String> parole = new ArrayList<>(List.of("pera", "mela", "kiwi", "banana"));
        Sorter.ordina(parole, String::compareTo);
        assertEquals(List.of("banana", "kiwi", "mela", "pera"), parole);
        List<Integer> numeri = new ArrayList<>(List.of(3, 1, 2));
        Sorter.ordina(numeri, (x, y) -> y - x);
        assertEquals(List.of(3, 2, 1), numeri);
    }

    @Test
    void ordinaCasiLimite() {
        List<Prodotto> vuota = new ArrayList<>();
        Sorter.ordina(vuota, new NameComparator());
        assertTrue(vuota.isEmpty());

        List<Prodotto> uno = new ArrayList<>(List.of(libro));
        Sorter.ordina(uno, new NameComparator());
        assertEquals(List.of(libro), uno);

        List<Prodotto> l = tutti();
        Sorter.ordina(l, null);
        assertEquals(tutti(), l); // comparatore null: nessuna modifica
        assertDoesNotThrow(() -> Sorter.ordina(null, new NameComparator()));
    }

}
*/