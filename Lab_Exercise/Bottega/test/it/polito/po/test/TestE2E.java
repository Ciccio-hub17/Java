/*package it.polito.po.test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.polito.po.App;
import it.polito.po.compare.NameComparator;
import it.polito.po.compare.PesoComparator;
import it.polito.po.compare.PrezzoComparator;
import it.polito.po.compare.Sorter;
import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.exceptions.CarrelloException;
import it.polito.po.exceptions.CatalogoException;
import it.polito.po.exceptions.ProdottoDuplicatoException;
import it.polito.po.exceptions.ProdottoNonTrovatoException;
import it.polito.po.io.CatalogoFile;
import it.polito.po.model.Carrello;
import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoFisico;
import it.polito.po.sconti.Sconto;
import it.polito.po.sconti.ScontoFisso;
import it.polito.po.sconti.ScontoPercentuale;

/**
 * Test end-to-end: percorre l'intero flusso dell'applicazione usando il
 * catalogo reale in data/catalogo.csv, dal file fino allo scontrino, e
 * verifica anche l'output di App.main.
 *
class TestE2E {

    private static final Path CATALOGO = Path.of("data", "catalogo.csv");

    private static Prodotto trova(List<Prodotto> catalogo, String id) {
        return catalogo.stream().filter(p -> p.getId().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void flussoCompleto(@TempDir Path dir)
            throws CatalogoException, CarrelloException, ArgomentoNonValidoException, IOException {
        // 1. catalogo da file
        List<Prodotto> catalogo = CatalogoFile.carica(CATALOGO);
        assertEquals(5, catalogo.size());
        assertEquals(List.of("P001", "D001", "A001", "P002", "P003"),
                catalogo.stream().map(Prodotto::getId).toList());
        assertEquals(34.00, trova(catalogo, "P001").getPrezzoLordo());
        assertEquals(16.50, trova(catalogo, "D001").getPrezzoLordo());
        assertEquals(10.39, trova(catalogo, "A001").getPrezzoLordo());
        assertEquals(1590.13, trova(catalogo, "P002").getPrezzoLordo());
        assertEquals(2114.28, trova(catalogo, "P003").getPrezzoLordo());

        // 2. carrello
        Carrello carrello = new Carrello();
        carrello.aggiungi(trova(catalogo, "P002"));
        carrello.aggiungi(trova(catalogo, "D001"));
        carrello.aggiungi(trova(catalogo, "A001"));
        carrello.aggiungi(trova(catalogo, "P003"));
        assertEquals(4, carrello.getSize());
        assertEquals(3731.30, carrello.getTotale());

        // 3. eccezioni del carrello
        assertThrows(ProdottoDuplicatoException.class,
                () -> carrello.aggiungi(new ProdottoFisico("P002", "Laptop ricondizionato", 999.0, 2500, 3500)));
        assertThrows(ProdottoNonTrovatoException.class, () -> carrello.rimuovi(trova(catalogo, "P001")));
        assertEquals(4, carrello.getSize());

        // 4. sconti
        Sconto s10 = new ScontoPercentuale(10.0);
        Sconto s5 = new ScontoFisso(5.0);
        assertEquals(3358.17, carrello.totaleConSconto(s10));
        assertEquals(3726.30, carrello.totaleConSconto(s5));
        assertEquals(3353.17, carrello.totaleConSconti(s10, s5));

        // 5. ordinamenti su una copia, il carrello resta nell'ordine di inserimento
        List<Prodotto> elementi = carrello.toList();
        Sorter.ordina(elementi, new PesoComparator());
        assertEquals(List.of("A001", "D001", "P003", "P002"), elementi.stream().map(Prodotto::getId).toList());
        Sorter.ordina(elementi, new PrezzoComparator());
        assertEquals(List.of("A001", "D001", "P002", "P003"), elementi.stream().map(Prodotto::getId).toList());
        Sorter.ordina(elementi, new NameComparator());
        assertEquals(List.of("A001", "D001", "P003", "P002"), elementi.stream().map(Prodotto::getId).toList());
        assertEquals(List.of("P002", "D001", "A001", "P003"),
                carrello.getItems().stream().map(Prodotto::getId).toList());

        // 6. scontrino su file
        Path scontrino = dir.resolve("scontrino.txt");
        carrello.salvaScontrino(scontrino);
        List<String> righe = Files.readAllLines(scontrino);
        assertEquals(6, righe.size());
        assertTrue(righe.get(1).startsWith("P002"));
        assertTrue(righe.get(4).startsWith("P003"));
        assertTrue(righe.get(5).matches("TOTALE\\s+3731[.,]30"), righe.get(5));

        // 7. il catalogo riscritto su file è equivalente a quello letto
        Path copia = dir.resolve("copia.csv");
        CatalogoFile.salva(catalogo, copia);
        assertEquals(catalogo, CatalogoFile.carica(copia));
    }

    @Test
    void appMainProduceOutputCompleto() throws IOException {
        PrintStream originale = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            App.main(new String[0]);
        } finally {
            System.setOut(originale);
        }
        String out = buffer.toString(StandardCharsets.UTF_8);

        // tutte le sezioni sono state eseguite, nell'ordine previsto
        List<String> sezioni = List.of("Catalogo", "Catalogo con errori", "Carrello", "Eccezioni del carrello",
                "Sconti", "Ordinamento per peso", "Ordinamento per prezzo", "Ordinamento per nome",
                "Comparator: stesse regole, forme diverse", "Scontrino");
        int pos = -1;
        for (String s : sezioni) {
            int i = out.indexOf("====== " + s, pos + 1);
            assertTrue(i > pos, "sezione mancante o fuori ordine: " + s);
            pos = i;
        }

        assertTrue(out.contains("Totale lordo carrello = 3731.3"));
        assertTrue(out.contains("Totale carrello con sconto del 10% e 5€ = 3353.17"));
        assertTrue(out.contains("Errore atteso: Riga 3: valore numerico non valido"));
        assertTrue(out.contains("già presente nel carrello"));
        assertTrue(out.contains("non presente nel carrello"));
        assertTrue(out.contains("Il prezzo base non può essere negativo: -10.0"));
        assertTrue(out.contains("Il prodotto da aggiungere non può essere null"));
        assertTrue(out.contains("Index 99 out of bounds"));
        assertTrue(out.contains("Scontrino salvato"));
        assertFalse(out.contains("inatteso"));

        // lo scontrino è stato effettivamente scritto
        Path scontrino = Path.of("data", "scontrino.txt");
        assertTrue(Files.exists(scontrino));
        List<String> righe = Files.readAllLines(scontrino);
        assertEquals(6, righe.size());
        assertTrue(righe.get(5).startsWith("TOTALE"));
    }

}
*/