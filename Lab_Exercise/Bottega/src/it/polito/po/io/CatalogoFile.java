package it.polito.po.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.exceptions.CatalogoException;
import it.polito.po.model.Abbonamento;
import it.polito.po.model.Prodotto;
import it.polito.po.model.ProdottoAssicurato;
import it.polito.po.model.ProdottoDigitale;
import it.polito.po.model.ProdottoFisico;

/**
 * Lettura e scrittura del catalogo su file di testo.
 *
 * Formato: una riga per prodotto, campi separati da ';'. Il primo campo è il
 * tipo e decide quanti e quali campi seguono:
 *
 *   FISICO;id;nome;prezzoBase;pesoGrammi;volumeCm3
 *   ASSICURATO;id;nome;prezzoBase;pesoGrammi;volumeCm3;valoreDichiarato
 *   DIGITALE;id;nome;prezzoBase;dimensioneMB
 *   ABBONAMENTO;id;nome;prezzoBase;durataMesi
 *
 * Le righe vuote e quelle che iniziano con '#' vengono ignorate.
 */
public class CatalogoFile {

    public static final String SEPARATORE = ";";


    private CatalogoFile() {
        // classe di sole funzioni statiche
    }

    /**
     * Legge il catalogo dal file indicato.
     *
     * @throws CatalogoException se il file non è leggibile, una riga è malformata
     *                           o compare due volte lo stesso codice
     */
    public static List<Prodotto> carica(Path file) throws CatalogoException {
        List<Prodotto> catalogo = new ArrayList<>();
        // try-with-resources: il reader viene chiuso automaticamente,
        // anche se dentro al blocco viene sollevata un'eccezione
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String riga;
            int numeroRiga = 0;
            while ((riga = reader.readLine()) != null) {
                numeroRiga++;
                riga = riga.strip();
                if (riga.isEmpty() || riga.startsWith("#")) {
                    continue;
                }
                Prodotto p = parseRiga(numeroRiga, riga);
                if (catalogo.contains(p)) {
                    throw new CatalogoException(numeroRiga, "codice duplicato '" + p.getId() + "'");
                }
                catalogo.add(p);
            }
        } catch (IOException e) {
            // incapsulo l'eccezione di basso livello in una del dominio,
            // conservandola come causa per non perdere informazione
            throw new CatalogoException("Impossibile leggere il catalogo '" + file + "'", e);
        }
        return catalogo;
    }

    /**
     * Scrive il catalogo sul file indicato, nello stesso formato letto da carica().
     * Se il file esiste viene sovrascritto.
     *
     * @throws IOException                 se il file non è scrivibile
     * @throws ArgomentoNonValidoException se il catalogo contiene un tipo di prodotto
     *                                     che il formato del file non prevede
     */
    public static void salva(List<Prodotto> catalogo, Path file) throws IOException, ArgomentoNonValidoException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("# tipo;id;nome;prezzoBase;...");
            writer.newLine();
            for (Prodotto p : catalogo) {
                writer.write(formattaRiga(p));
                writer.newLine();
            }
        }
    }

    private static Prodotto parseRiga(int numeroRiga, String riga) throws CatalogoException {
        String[] campi = riga.split(SEPARATORE);
        String tipo = campi[0].strip().toUpperCase();
        try {
            switch (tipo) {
                case "FISICO" -> {
                    controllaCampi(numeroRiga, campi, 6);
                    return new ProdottoFisico(campi[1].strip(), campi[2].strip(),
                            Double.parseDouble(campi[3]), Integer.parseInt(campi[4].strip()),
                            Integer.parseInt(campi[5].strip()));
                }
                case "ASSICURATO" -> {
                    controllaCampi(numeroRiga, campi, 7);
                    return new ProdottoAssicurato(campi[1].strip(), campi[2].strip(),
                            Double.parseDouble(campi[3]), Integer.parseInt(campi[4].strip()),
                            Integer.parseInt(campi[5].strip()), Double.parseDouble(campi[6]));
                }
                case "DIGITALE" -> {
                    controllaCampi(numeroRiga, campi, 5);
                    return new ProdottoDigitale(campi[1].strip(), campi[2].strip(),
                            Double.parseDouble(campi[3]), Integer.parseInt(campi[4].strip()));
                }
                case "ABBONAMENTO" -> {
                    controllaCampi(numeroRiga, campi, 5);
                    return new Abbonamento(campi[1].strip(), campi[2].strip(),
                            Double.parseDouble(campi[3]), Integer.parseInt(campi[4].strip()));
                }
                default -> throw new CatalogoException(numeroRiga, "tipo di prodotto sconosciuto '" + tipo + "'");
            }
        } catch (NumberFormatException e) {
            throw new CatalogoException(numeroRiga, "valore numerico non valido (" + e.getMessage() + ")", e);
        } catch (ArgomentoNonValidoException e) {
            // sollevata dai costruttori del modello quando i valori sono fuori dominio
            throw new CatalogoException(numeroRiga, e.getMessage(), e);
        }
    }

    private static void controllaCampi(int numeroRiga, String[] campi, int attesi) throws CatalogoException {
        if (campi.length != attesi) {
            throw new CatalogoException(numeroRiga,
                    "attesi " + attesi + " campi, trovati " + campi.length);
        }
    }

    private static String formattaRiga(Prodotto p) throws ArgomentoNonValidoException {
        String base = p.getId() + SEPARATORE + p.getNome() + SEPARATORE + p.getPrezzoBase();
        return switch (p) {
            case ProdottoAssicurato pa -> "ASSICURATO" + SEPARATORE + base + SEPARATORE + pa.getPesoGrammi()
                    + SEPARATORE + pa.getVolumeCm3() + SEPARATORE + pa.getValoreDichiarato();
            case ProdottoFisico pf -> "FISICO" + SEPARATORE + base + SEPARATORE + pf.getPesoGrammi()
                    + SEPARATORE + pf.getVolumeCm3();
            case ProdottoDigitale pd -> "DIGITALE" + SEPARATORE + base + SEPARATORE + pd.getDimensioneMB();
            case Abbonamento a -> "ABBONAMENTO" + SEPARATORE + base + SEPARATORE + a.getDurataMesi();
            default -> throw new ArgomentoNonValidoException("Tipo di prodotto non serializzabile: " + p.getClass());
        };
    }

}
