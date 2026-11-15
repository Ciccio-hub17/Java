package it.polito.po.test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.exceptions.CatalogoException;
import it.polito.po.io.CatalogoFile;
import it.polito.po.model.Abbonamento;
import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoAssicurato;
import it.polito.po.model.ProdottoDigitale;
import it.polito.po.model.ProdottoFisico;

class TestCatalogoFile {

    private static Path scrivi(Path dir, String contenuto) throws IOException {
        Path file = dir.resolve("catalogo.csv");
        Files.writeString(file, contenuto);
        return file;
    }

    @Test
    void caricaTuttiITipi(@TempDir Path dir) throws IOException, CatalogoException {
        Path file = scrivi(dir, """
                FISICO;P001;Libro;25.0;500;1000
                ASSICURATO;P003;Fotocamera reflex;1599.0;900;2000;1600.00
                DIGITALE;D001;Ebook;15.0;3
                ABBONAMENTO;A001;Abbonamento mensile;9.99;6
                """);
        List<Prodotto> catalogo = CatalogoFile.carica(file);
        assertEquals(4, catalogo.size());

        ProdottoFisico libro = assertInstanceOf(ProdottoFisico.class, catalogo.get(0));
        assertEquals("P001", libro.getId());
        assertEquals("Libro", libro.getNome());
        assertEquals(25.0, libro.getPrezzoBase());
        assertEquals(500, libro.getPesoGrammi());
        assertEquals(1000, libro.getVolumeCm3());

        ProdottoAssicurato reflex = assertInstanceOf(ProdottoAssicurato.class, catalogo.get(1));
        assertEquals(1600.0, reflex.getValoreDichiarato());
        assertEquals(2114.28, reflex.getPrezzoLordo());

        ProdottoDigitale ebook = assertInstanceOf(ProdottoDigitale.class, catalogo.get(2));
        assertEquals(3, ebook.getDimensioneMB());

        Abbonamento abb = assertInstanceOf(Abbonamento.class, catalogo.get(3));
        assertEquals(6, abb.getDurataMesi());
    }

    @Test
    void ignoraCommentiRigheVuoteESpazi(@TempDir Path dir) throws IOException, CatalogoException {
        Path file = scrivi(dir, "# intestazione\n\n   \n  digitale ; D001 ; Ebook ; 15.0 ; 3  \n");
        List<Prodotto> catalogo = CatalogoFile.carica(file);
        assertEquals(1, catalogo.size());
        assertEquals("D001", catalogo.get(0).getId());
        assertEquals("Ebook", catalogo.get(0).getNome());
    }

    @Test
    void fileVuoto(@TempDir Path dir) throws IOException, CatalogoException {
        assertTrue(CatalogoFile.carica(scrivi(dir, "")).isEmpty());
    }

    @Test
    void fileInesistente(@TempDir Path dir) {
        Path file = dir.resolve("non_esiste.csv");
        CatalogoException e = assertThrows(CatalogoException.class, () -> CatalogoFile.carica(file));
        assertEquals(-1, e.getRiga());
        assertInstanceOf(IOException.class, e.getCause());
        assertTrue(e.getMessage().contains("non_esiste.csv"));
    }

    @Test
    void numeroNonValido(@TempDir Path dir) throws IOException {
        Path file = scrivi(dir, "FISICO;P001;Libro;25.0;500;1000\nDIGITALE;D001;Ebook;quindici;3\n");
        CatalogoException e = assertThrows(CatalogoException.class, () -> CatalogoFile.carica(file));
        assertEquals(2, e.getRiga());
        assertTrue(e.getMessage().startsWith("Riga 2:"));
        assertInstanceOf(NumberFormatException.class, e.getCause());
    }

    @Test
    void numeroDiCampiErrato(@TempDir Path dir) throws IOException {
        Path pochi = scrivi(dir, "FISICO;P001;Libro;25.0\n");
        assertEquals(1, assertThrows(CatalogoException.class, () -> CatalogoFile.carica(pochi)).getRiga());
        Path troppi = scrivi(dir, "DIGITALE;D001;Ebook;15.0;3;extra\n");
        assertEquals(1, assertThrows(CatalogoException.class, () -> CatalogoFile.carica(troppi)).getRiga());
    }

    @Test
    void tipoSconosciuto(@TempDir Path dir) throws IOException {
        Path file = scrivi(dir, "# commento\n\nSERVIZIO;S001;Pulizie;10.0\n");
        CatalogoException e = assertThrows(CatalogoException.class, () -> CatalogoFile.carica(file));
        assertEquals(3, e.getRiga()); // il numero di riga conta anche commenti e righe vuote
        assertTrue(e.getMessage().contains("SERVIZIO"));
    }

    @Test
    void valoreFuoriDominio(@TempDir Path dir) throws IOException {
        Path file = scrivi(dir, "ABBONAMENTO;A001;Mensile;9.99;0\n");
        CatalogoException e = assertThrows(CatalogoException.class, () -> CatalogoFile.carica(file));
        assertEquals(1, e.getRiga());
        assertInstanceOf(ArgomentoNonValidoException.class, e.getCause());
        assertTrue(e.getMessage().contains("almeno un mese"));

        Path prezzoNegativo = scrivi(dir, "FISICO;P001;Libro;-25.0;500;1000\n");
        assertThrows(CatalogoException.class, () -> CatalogoFile.carica(prezzoNegativo));
    }

    @Test
    void codiceDuplicato(@TempDir Path dir) throws IOException {
        Path file = scrivi(dir, "DIGITALE;D001;Ebook;15.0;3\nABBONAMENTO;D001;Mensile;9.99;6\n");
        CatalogoException e = assertThrows(CatalogoException.class, () -> CatalogoFile.carica(file));
        assertEquals(2, e.getRiga());
        assertTrue(e.getMessage().contains("D001"));
    }

    @Test
    void salvaERicarica(@TempDir Path dir) throws IOException, CatalogoException, ArgomentoNonValidoException {
        List<Prodotto> originale = List.of(
                new ProdottoFisico("P001", "Libro", 25.0, 500, 1000),
                new ProdottoDigitale("D001", "Ebook", 15.0, 3),
                new Abbonamento("A001", "Abbonamento mensile", 9.99, 6),
                new ProdottoAssicurato("P003", "Fotocamera reflex", 1599.0, 900, 2000, 1600.0));
        Path file = dir.resolve("out.csv");
        CatalogoFile.salva(originale, file);
        List<Prodotto> riletto = CatalogoFile.carica(file);
        assertEquals(originale, riletto);
        for (int i = 0; i < originale.size(); i++) {
            assertEquals(originale.get(i).getClass(), riletto.get(i).getClass());
            assertEquals(originale.get(i).getNome(), riletto.get(i).getNome());
            assertEquals(originale.get(i).getPrezzoLordo(), riletto.get(i).getPrezzoLordo());
        }
    }

    @Test
    void salvaSovrascrive(@TempDir Path dir) throws IOException, CatalogoException, ArgomentoNonValidoException {
        Path file = scrivi(dir, "DIGITALE;D001;Ebook;15.0;3\nDIGITALE;D002;Ebook2;15.0;3\n");
        CatalogoFile.salva(List.of(new Abbonamento("A001", "Mensile", 9.99, 6)), file);
        List<Prodotto> riletto = CatalogoFile.carica(file);
        assertEquals(1, riletto.size());
        assertEquals("A001", riletto.get(0).getId());
    }

    @Test
    void salvaInCartellaInesistente(@TempDir Path dir) {
        Path file = dir.resolve("manca").resolve("out.csv");
        assertThrows(IOException.class, () -> CatalogoFile.salva(List.of(), file));
    }

}
