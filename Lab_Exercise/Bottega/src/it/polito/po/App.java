package it.polito.po;

import java.nio.file.Path;
import java.util.List;
/* 
import it.polito.po.compare.Comparator;
import it.polito.po.compare.NameComparator;
import it.polito.po.compare.PesoComparator;
import it.polito.po.compare.PrezzoComparator;
import it.polito.po.compare.Sorter;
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
*/

import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.exceptions.CatalogoException;
import it.polito.po.io.CatalogoFile;
import it.polito.po.model.Abbonamento;
import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoAssicurato;
import it.polito.po.model.ProdottoDigitale;
import it.polito.po.model.ProdottoFisico;

public class App {

    private static final Path FILE_CATALOGO = Path.of("data", "catalogo.csv");
    private static final Path FILE_CATALOGO_ERRATO = Path.of("data", "catalogo_errato.csv");
    private static final Path FILE_SCONTRINO = Path.of("data", "scontrino.txt");

    public static void main( String[] args ) {

        try {
        Prodotto p1 = new ProdottoFisico("P001", "Libro", 25.0, 500, 1000);
        Prodotto p2 = new ProdottoDigitale("D001", "Ebook", 15.0, 3);
        Prodotto p3 = new Abbonamento("A001", "Abbonamento mensile", 9.99, 6);
        Prodotto p4 = new ProdottoFisico("P002", "Laptop", 1299.0, 2500, 3500);
        Prodotto p5 = new ProdottoAssicurato("P002", "Fotocamera reflex", 1599.0, 900, 2000, 1600.00);
        } catch (ArgomentoNonValidoException e ) {
            IO.println("argomenti non validi");
        }

        IO.println("====== Catalogo (letto da " + FILE_CATALOGO + ") =======");

        List<Prodotto> catalogo;
        try {
            catalogo = CatalogoFile.carica(FILE_CATALOGO);
        } catch (CatalogoException e) {
            // senza catalogo il programma non può proseguire
            IO.println("Errore nel caricamento del catalogo: " + e.getMessage());
            return;
        }

        stampaProdotti(catalogo);

        IO.println("====== Catalogo con errori (" + FILE_CATALOGO_ERRATO + ") =======");

        try {
            CatalogoFile.carica(FILE_CATALOGO_ERRATO);
            IO.println("Nessun errore (inatteso)");
        } catch (CatalogoException e) {
            IO.println("Errore atteso: " + e.getMessage());
            if (e.getCause() != null) {
                IO.println("  causa: " + e.getCause().getClass().getSimpleName());
            }
        }

        IO.println("====== Carrello =======");
/* 
        Carrello carrello = new Carrello();

        try {
            carrello.aggiungi(trova(catalogo, "P002"));
            carrello.aggiungi(trova(catalogo, "D001"));
            carrello.aggiungi(trova(catalogo, "A001"));
            carrello.aggiungi(trova(catalogo, "P003"));
        } catch (ProdottoDuplicatoException e) {
            IO.println("Errore inatteso: " + e.getMessage());
            return;
        }

        for (Prodotto p : carrello.getItems()) {
            IO.println(p + " - Prezzo lordo: " + p.getPrezzoLordo());
        }

        IO.println("Totale lordo carrello = " + carrello.getTotale());

        IO.println("====== Eccezioni del carrello =======");

        // Lo stesso codice non può comparire due volte: aggiungi() solleva ProdottoDuplicatoException
        try {
            carrello.aggiungi(new ProdottoFisico("P002", "Laptop ricondizionato", 999.0, 2500, 3500));
        } catch (ProdottoDuplicatoException e) {
            IO.println("Errore atteso: " + e.getMessage());
        }

        // Rimuovere un prodotto assente: rimuovi() solleva ProdottoNonTrovatoException
        try {
            carrello.rimuovi(trova(catalogo, "P001"));
        } catch (ProdottoNonTrovatoException e) {
            IO.println("Errore atteso: " + e.getMessage());
        }

        // Catturando la classe base si gestiscono entrambi i casi con un solo catch
        try {
            carrello.rimuovi(trova(catalogo, "P001"));
        } catch (CarrelloException e) {
            IO.println("Errore atteso (catch sulla classe base): " + e.getMessage());
        }

        // Argomenti non validi: eccezioni unchecked, non serve dichiararle con throws
        try {
            new ProdottoFisico("X001", "Prodotto impossibile", -10.0, 100, 100);
        } catch (IllegalArgumentException e) {
            IO.println("Errore atteso: " + e.getMessage());
        }

        try {
            carrello.getItem(99);
        } catch (IndexOutOfBoundsException e) {
            IO.println("Errore atteso: " + e.getMessage());
        }

        IO.println("====== Sconti =======");
        // chiamata a metodo di classe carrello con singolo sconto
        // chiamata a metodo di classe carrello con promo (due sconti)
        Sconto s10 = new ScontoPercentuale(10.0);
        IO.println(s10.toString() + ". Totale carrello: "+ carrello.totaleConSconto(s10));
        Sconto s5e = new ScontoFisso(5.0);
        IO.println(s5e.toString() + ". Totale carrello: "+ carrello.totaleConSconto(s5e));

        IO.println("Totale carrello con sconto del 10% e 5€ = " + carrello.totaleConSconti(s10, s5e));

        IO.println("====== Ordinamento per peso =======");

        // toList() restituisce una copia: ordinarla non cambia l'ordine nel carrello
        List<Prodotto> elementi = carrello.toList();
        PesoComparator pc = new PesoComparator();

        Sorter.ordina(elementi, pc);

        stampaProdotti(elementi);

        IO.println("====== Ordinamento per prezzo =======");

        PrezzoComparator prc = new PrezzoComparator();
        Sorter.ordina(elementi, prc);

        stampaProdotti(elementi);

        IO.println("====== Ordinamento per nome =======");

        NameComparator nc = new NameComparator();
        Sorter.ordina(elementi, nc);

        stampaProdotti(elementi);

        IO.println("====== Comparator: stesse regole, forme diverse =======");

        // Comparator ha un solo metodo astratto: è un'interfaccia funzionale.
        // Lo stesso criterio "per nome" si può scrivere in quattro modi equivalenti.

        // 1. Classe dedicata: riutilizzabile ovunque, può avere stato e metodi di supporto.
        Comparator<Prodotto> perNomeClasse = new NameComparator();

        // 2. Classe anonima: implementazione "usa e getta" scritta sul posto.
        Comparator<Prodotto> perNomeAnonima = new Comparator<Prodotto>() {
            @Override
            public int compare(Prodotto a, Prodotto b) {
                return a.getNome().compareToIgnoreCase(b.getNome());
            }
        };

        // 3. Lambda: stessa cosa della classe anonima, senza la cerimonia.
        Comparator<Prodotto> perNomeLambda = (a, b) -> a.getNome().compareToIgnoreCase(b.getNome());

        // 4. Method reference: il metodo d'istanza confrontaNome(Prodotto) ha già la forma giusta.
        Comparator<Prodotto> perNomeRef = Prodotto::confrontaNome;

        List<Prodotto> prova = carrello.toList();
        List<String> etichette = List.of("classe dedicata  ", "classe anonima   ", "lambda           ", "method reference ");
        List<Comparator<Prodotto>> forme = List.of(perNomeClasse, perNomeAnonima, perNomeLambda, perNomeRef);
        for (int i = 0; i < forme.size(); i++) {
            Sorter.ordina(prova, forme.get(i).inverso()); // parto da un ordine diverso...
            Sorter.ordina(prova, forme.get(i));           // ...e ottengo sempre lo stesso risultato
            IO.println(etichette.get(i) + " -> " + nomi(prova));
        }

        IO.println("--- lambda scritta direttamente nella chiamata ---");

        // Per prezzo decrescente: lambda a blocco, con più istruzioni.
        Sorter.ordina(prova, (a, b) -> {
            double diff = b.getPrezzoLordo() - a.getPrezzoLordo();
            if (diff < 0) return -1;
            if (diff > 0) return 1;
            return 0;
        });
        IO.println("Prezzo decrescente -> " + nomi(prova));

        // Per peso: Integer.compare fa il lavoro, PesoComparator.pesoDi dà il peso (0 per i non fisici).
        Sorter.ordina(prova, (a, b) -> Integer.compare(PesoComparator.pesoDi(a), PesoComparator.pesoDi(b)));
        IO.println("Peso crescente     -> " + nomi(prova));

        // Per lunghezza del nome: anche un criterio inventato al momento è un Comparator.
        Sorter.ordina(prova, (a, b) -> a.getNome().length() - b.getNome().length());
        IO.println("Nome più corto     -> " + nomi(prova));

        IO.println("--- riuso dello stesso comparatore ---");

        // Un comparatore è un oggetto: lo stesso si passa a chiamate diverse, su liste diverse,
        // e con inverso() se ne ricava l'ordine rovesciato senza riscriverlo.
        Comparator<Prodotto> perPrezzo = new PrezzoComparator();
        List<Prodotto> catalogoOrdinato = new java.util.ArrayList<>(catalogo);
        Sorter.ordina(catalogoOrdinato, perPrezzo);
        IO.println("Catalogo per prezzo         -> " + nomi(catalogoOrdinato));
        Sorter.ordina(prova, perPrezzo);
        IO.println("Carrello per prezzo         -> " + nomi(prova));
        Sorter.ordina(prova, perPrezzo.inverso());
        IO.println("Carrello per prezzo inverso -> " + nomi(prova));

        // La libreria standard ha la stessa idea: java.util.Comparator e List.sort.
        prova.sort(java.util.Comparator.comparing(Prodotto::getNome));
        IO.println("List.sort + java.util.Comparator -> " + nomi(prova));

        IO.println("====== Scontrino (scritto su " + FILE_SCONTRINO + ") =======");

        try {
            carrello.salvaScontrino(FILE_SCONTRINO);
            IO.println("Scontrino salvato");
        } catch (IOException e) {
            IO.println("Impossibile salvare lo scontrino: " + e.getMessage());
        }
*/
    }

    private static void stampaProdotti(List<Prodotto> prodotti) {
        for (Prodotto p : prodotti) {
            IO.println(p);
        }
    }

    private static String nomi(List<Prodotto> prodotti) {
        StringBuilder sb = new StringBuilder();
        for (Prodotto p : prodotti) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(p.getNome());
        }
        return sb.toString();
    }

    private static Prodotto trova(List<Prodotto> catalogo, String id) {
        for (Prodotto p : catalogo) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Codice non presente nel catalogo: " + id);
    }
}
