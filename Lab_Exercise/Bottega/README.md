# Bottega PO

La Bottega PO è un piccolo negozio che vende tre famiglie di articoli: oggetti fisici che vanno spediti, prodotti digitali scaricabili e abbonamenti a servizi. Si vuole realizzare in Java il modello del catalogo e del carrello, con il calcolo dei prezzi, l'applicazione di sconti, l'ordinamento degli articoli e la lettura e scrittura del catalogo su file.

Tutte le classi vanno collocate nel package `it.polito.po` e nei sotto-package indicati in ciascun requisito. Gli importi sono in euro e, salvo diversa indicazione, ogni risultato monetario va arrotondato a due cifre decimali (arrotondamento al centesimo più vicino).

## R1. Articoli del catalogo

Package `it.polito.po.model`.

Ogni articolo in vendita è descritto da:

- un **codice** (stringa), deciso dalla Bottega, che identifica l'articolo. Se il codice non viene fornito (stringa nulla o vuota) il sistema ne genera uno automaticamente con il prefisso `GEN-`;
- un **nome** parlante, che non può essere nullo né composto solo da spazi;
- un **prezzo base**, numero decimale non negativo.

Il codice è l'identità commerciale dell'articolo: due articoli con lo stesso codice sono *lo stesso articolo*, anche se nome o prezzo differiscono. Questa regola deve valere ovunque un articolo venga confrontato con un altro (ad esempio dentro una collezione).

Definire la classe astratta `Prodotto` con il costruttore `Prodotto(String codice, String nome, Double prezzoBase)` e i getter `getId()`, `getNome()`, `getPrezzoBase()`. La classe deve ridefinire `equals()` e `hashCode()` in modo coerente con l'identità basata sul codice; nessuna sottoclasse deve poter cambiare questa regola.

### Prezzo lordo

Il prezzo pagato dal cliente, restituito da `getPrezzoLordo()`, si calcola **sempre nello stesso modo**:

```
prezzo lordo = prezzo base + prezzo base × aliquota IVA + costi extra
```

L'algoritmo è fisso e non ridefinibile. Ogni famiglia di articoli fornisce la propria aliquota e i propri costi extra tramite i metodi astratti `getAliquotaIva()` e `getExtraCosti()`, che restituiscono un `Double`. Se gli extra sono assenti (`null`) valgono zero. Il risultato va arrotondato al centesimo.

Le aliquote dipendono dalla famiglia dell'articolo e non sono modificabili dall'esterno:

| Famiglia | Classe | IVA | Costi extra |
|---|---|---|---|
| Oggetto fisico | `ProdottoFisico` | 22% | costo di spedizione (vedi R2) |
| Oggetto fisico assicurato | `ProdottoAssicurato` | 22% | spedizione + assicurazione (vedi R2) |
| Prodotto digitale | `ProdottoDigitale` | 10% | nessuno |
| Abbonamento | `Abbonamento` | 4% | nessuno |

### Le quattro famiglie

- `ProdottoFisico(String codice, String nome, Double prezzoBase, int pesoGrammi, int volumeCm3)`: peso in grammi e volume in cm³, entrambi non negativi, con i getter `getPesoGrammi()` e `getVolumeCm3()`.
- `ProdottoAssicurato(String codice, String nome, Double prezzoBase, int pesoGrammi, int volumeCm3, Double valoreDichiarato)`: è un prodotto fisico che viaggia assicurato per un valore dichiarato non negativo, leggibile con `getValoreDichiarato()`.
- `ProdottoDigitale(String codice, String nome, Double prezzoBase, int dimensioneMB)`: dimensione in MB non negativa, leggibile con `getDimensioneMB()`.
- `Abbonamento(String codice, String nome, Double prezzoBase, int durataMesi)`: durata di almeno un mese, leggibile con `getDurataMesi()`.

Ogni classe deve avere un `toString()` che riporti codice, nome e prezzo lordo, seguiti dalle informazioni specifiche della famiglia.

### Argomenti non validi

Ogni costruttore controlla i propri argomenti e, se uno di essi è fuori dominio (nome vuoto, prezzo o peso negativo, durata zero, ...), solleva `ArgomentoNonValidoException` (package `it.polito.po.exceptions`), un'eccezione **checked** il cui messaggio descrive il problema. Chi costruisce un articolo deve quindi gestirla o dichiararla.

## R2. Spedizione e assicurazione

Package `it.polito.po.model`.

Gli oggetti fisici sono *spedibili*. Definire l'interfaccia `Spedibile` con i metodi `getPesoGrammi()` e `getVolumeCm3()` e un metodo con implementazione di default `calcolaCostoSpedizione()` che applica la policy aziendale:

```
costo = peso in grammi × 0.002 + volume in cm³ × 0.0001
```

Se il costo così ottenuto è inferiore a **3,50 €** si applica comunque 3,50 € (soglia minima per non spedire in perdita); altrimenti il costo è arrotondato al centesimo.

L'interfaccia espone inoltre il metodo statico `assicurazione(Double valoreDichiarato)`, che restituisce il **10%** del valore dichiarato arrotondato al centesimo, oppure zero se il valore è nullo o non positivo.

`ProdottoFisico` implementa `Spedibile` e usa il costo di spedizione come costi extra. `ProdottoAssicurato` aggiunge l'assicurazione: i suoi costi extra sono la somma di spedizione e assicurazione.

### Esempio di calcolo

| Articolo | Base | IVA | Spedizione | Assicurazione | Lordo |
|---|---|---|---|---|---|
| Libro (fisico, 500 g, 1000 cm³) | 25,00 | 5,50 | 1,10 → **3,50** | – | **34,00** |
| Laptop (fisico, 2500 g, 3500 cm³) | 1299,00 | 285,78 | 5,35 | – | **1590,13** |
| Fotocamera reflex (assicurato, 900 g, 2000 cm³, valore 1600) | 1599,00 | 351,78 | 2,00 → **3,50** | 160,00 | **2114,28** |
| Ebook (digitale, 3 MB) | 15,00 | 1,50 | – | – | **16,50** |
| Abbonamento mensile (6 mesi) | 9,99 | 0,40 | – | – | **10,39** |

## R3. Carrello

Package `it.polito.po.model`.

Il cliente riempie un `Carrello`, una collezione ordinata di articoli in cui ogni codice può comparire **una sola volta**. La classe offre:

- `aggiungi(Prodotto p)`: inserisce l'articolo in coda. Solleva `ArgomentoNonValidoException` se `p` è `null` e `ProdottoDuplicatoException` se un articolo con lo stesso codice è già presente.
- `rimuovi(Prodotto p)`: toglie l'articolo con quel codice. Solleva `ArgomentoNonValidoException` se `p` è `null` e `ProdottoNonTrovatoException` se non c'è nessun articolo con quel codice.
- `getSize()` e `getItem(int indice)`: numero di voci e voce alla posizione indicata (la prima è la posizione 0).
- `getItems()`: una vista del contenuto che **non** permette di modificare il carrello.
- `toList()`: una **copia** del contenuto, che il chiamante può modificare o ordinare liberamente senza effetti sul carrello.
- `getTotale()`: somma dei prezzi lordi delle voci, arrotondata al centesimo.

`ProdottoDuplicatoException` e `ProdottoNonTrovatoException` (package `it.polito.po.exceptions`) sono eccezioni checked, entrambe sottoclassi della classe astratta `CarrelloException`, così che chi lo desidera possa gestire i due casi con un solo `catch`. Entrambe conservano l'articolo che ha causato il problema, accessibile con `getProdotto()`.

## R4. Sconti

Package `it.polito.po.sconti`.

Il carrello consente di applicare promozioni. Uno sconto è un oggetto che implementa l'interfaccia `Sconto`, con l'unico metodo `applica(Double importo)` che restituisce l'importo scontato, arrotondato al centesimo. Sono richieste due implementazioni:

- `ScontoPercentuale(Double percento)`: riduce l'importo della percentuale indicata, compresa tra 0 e 100.
- `ScontoFisso(Double valore)`: sottrae un importo fisso non negativo; il risultato non scende mai sotto zero.

Un argomento fuori dall'intervallo ammesso provoca `ArgomentoNonValidoException`.

Il carrello espone `totaleConSconto(Sconto s)`, che applica lo sconto al totale, e `totaleConSconti(Sconto s1, Sconto s2)`, che applica i due sconti **in sequenza** (il secondo sull'importo già ridotto dal primo). Uno sconto `null` viene ignorato.

## R5. Ordinamento

Package `it.polito.po.compare`.

Quando si consulta il catalogo l'operatore vuole poterlo ordinare secondo criteri diversi. Senza usare `java.util.Comparator` né `Collections.sort`, definire:

- l'interfaccia generica `Comparator<T>` con il metodo `int compare(T a, T b)`, che restituisce un valore negativo se `a` precede `b`, positivo se lo segue, zero se sono equivalenti. L'interfaccia deve essere **funzionale** (un solo metodo astratto) e offrire il metodo di default `inverso()`, che restituisce un comparatore con l'ordine rovesciato;
- la classe `Sorter` con il metodo statico generico `ordina(List<T> elementi, Comparator<T> c)`, che ordina la lista **sul posto** secondo il comparatore. Lista o comparatore `null` lasciano tutto invariato;
- tre criteri per i prodotti:
  - `NameComparator`: alfabetico per nome, senza distinguere maiuscole e minuscole (è l'ordine "naturale" del catalogo);
  - `PrezzoComparator`: per prezzo lordo crescente; a parità di prezzo vale l'ordine per nome;
  - `PesoComparator`: per peso crescente, considerando che gli articoli non fisici pesano **zero**; a parità di peso vale l'ordine per nome.

Il metodo `confrontaNome(Prodotto altro)` di `Prodotto` deve avere la forma giusta per essere usato come `Comparator<Prodotto>` tramite method reference (`Prodotto::confrontaNome`).

## R6. Catalogo su file

Package `it.polito.po.io`.

Il catalogo arriva da un file di testo (`data/catalogo.csv`). Ogni riga descrive un articolo con i campi separati da `;`. Il primo campo è il tipo e decide quanti e quali campi seguono:

| Tipo | Campi | Esempio |
|---|---|---|
| `FISICO` | codice; nome; prezzo base; peso in grammi; volume in cm³ | `FISICO;P001;Libro;25.0;500;1000` |
| `ASSICURATO` | come `FISICO`, più il valore dichiarato | `ASSICURATO;P003;Fotocamera reflex;1599.0;900;2000;1600.00` |
| `DIGITALE` | codice; nome; prezzo base; dimensione in MB | `DIGITALE;D001;Ebook;15.0;3` |
| `ABBONAMENTO` | codice; nome; prezzo base; durata in mesi | `ABBONAMENTO;A001;Abbonamento mensile;9.99;6` |

Prezzo base e valore dichiarato sono decimali con il punto; peso, volume, dimensione e durata sono interi. Gli spazi attorno ai campi vanno ignorati, così come le righe vuote e quelle che iniziano con `#` (commenti). Il tipo non distingue maiuscole e minuscole.

File di esempio:

```
# tipo;id;nome;prezzoBase;...
FISICO;P001;Libro;25.0;500;1000
DIGITALE;D001;Ebook;15.0;3
ABBONAMENTO;A001;Abbonamento mensile;9.99;6
FISICO;P002;Laptop;1299.0;2500;3500
ASSICURATO;P003;Fotocamera reflex;1599.0;900;2000;1600.00
```

Definire la classe `CatalogoFile` con i metodi statici:

- `List<Prodotto> carica(Path file)`: legge il file e restituisce gli articoli nell'ordine in cui compaiono. **Una sola riga non valida impedisce il caricamento dell'intero catalogo.** Sono non valide le righe con tipo sconosciuto, numero di campi diverso da quello atteso, valore numerico non interpretabile, valore fuori dominio (prezzo negativo, durata zero, ...) o codice già comparso in una riga precedente. In tutti questi casi, e se il file non è leggibile, il metodo solleva `CatalogoException` (package `it.polito.po.exceptions`, checked). Quando l'errore nasce da una riga, il messaggio inizia con `Riga N:` e `getRiga()` restituisce `N`, contando anche righe vuote e commenti; altrimenti `getRiga()` vale -1. L'eccezione originale (di I/O, di conversione numerica o di validazione) va conservata come causa.
- `salva(List<Prodotto> catalogo, Path file)`: riscrive il catalogo nello stesso formato, preceduto dalla riga di commento `# tipo;id;nome;prezzoBase;...`, sovrascrivendo il file se esiste. Propaga `IOException` e solleva `ArgomentoNonValidoException` se incontra un tipo di prodotto che il formato non prevede.

In `data/catalogo_errato.csv` c'è un esempio con un prezzo scritto in lettere: il caricamento deve fallire indicando la riga 3.

### Scontrino

`Carrello` offre `salvaScontrino(Path file)`, che scrive su file lo scontrino del carrello e propaga l'eventuale `IOException`. Il formato è: una prima riga `=== Scontrino Bottega PO ===`, una riga per voce con codice (8 caratteri, allineato a sinistra), nome (30 caratteri, a sinistra) e prezzo lordo (10 caratteri, a destra, due decimali), e una riga finale con l'etichetta `TOTALE` e il totale allineato nella stessa colonna. Per un carrello con tutti gli articoli del catalogo di esempio tranne il Libro:

```
=== Scontrino Bottega PO ===
P002     Laptop                            1590,13
D001     Ebook                               16,50
A001     Abbonamento mensile                 10,39
P003     Fotocamera reflex                 2114,28
TOTALE                                     3731,30
```

Lettura e scrittura devono usare `try-with-resources`, in modo che i file vengano chiusi anche in caso di errore.

## R7. Applicazione dimostrativa

La classe `App` (package `it.polito.po`) contiene il `main`, che mostra l'intero flusso: carica il catalogo da file, mostra l'errore del catalogo errato, riempie un carrello, prova a inserire un duplicato e a rimuovere un articolo assente, applica gli sconti, ordina per nome, prezzo e peso (anche in ordine inverso), confronta le diverse forme con cui si può scrivere un `Comparator` (classe dedicata, classe anonima, lambda, method reference) e infine scrive lo scontrino in `data/scontrino.txt`.

---

## Soluzione

Quanto segue descrive il codice sviluppato a lezione.

### UML

![UML](./img/uml.png)

Il diagramma è generato da `img/uml.puml` con PlantUML.

### Note sull'implementazione

- **Modello**: `Prodotto` è astratta; `getPrezzoLordo()` è `final` (template method) e delega alle sottoclassi solo aliquota ed extra. `equals()` e `hashCode()` sono `final` e usano il codice. `ProdottoAssicurato` estende `ProdottoFisico` e chiama `super.getExtraCosti()` per riusare il calcolo della spedizione. `Carrello` tiene gli articoli in una `List<Prodotto>`: `getItems()` restituisce `Collections.unmodifiableList`, `toList()` una `ArrayList` copia.
- **Sconti**: l'interfaccia `Sconto` rende il carrello indipendente dal tipo di promozione; la composizione in sequenza è una semplice applicazione ripetuta.
- **Ordinamento**: `Comparator<T>` è annotata `@FunctionalInterface`; `inverso()` è una lambda che scambia gli argomenti. `Sorter.ordina` è un selection sort generico che lavora con `get` e `set`. `App` mostra le quattro forme a confronto e il riuso dello stesso comparatore su liste diverse.
- **File**: `CatalogoFile.carica` fa il parsing con uno `switch` sul tipo e converte `NumberFormatException` e `ArgomentoNonValidoException` in `CatalogoException` con il numero di riga; `salva` usa un pattern matching `switch` sul tipo del prodotto.
- **Eccezioni**: `CarrelloException` (checked, astratta) è la radice di `ProdottoDuplicatoException` e `ProdottoNonTrovatoException`; `CatalogoException` incapsula errori di I/O e di formato conservando riga e causa; `ArgomentoNonValidoException` è checked, quindi chi costruisce un prodotto o uno sconto deve gestirla o dichiararla. Nei test i prodotti di prova si creano in `@BeforeEach`, perché un inizializzatore di campo non può dichiarare eccezioni checked. `App` mostra anche il multi-catch (`catch (A | B e)`).

### Test

In `test/` ci sono gli unit test di ogni componente (modello, sconti, comparatori e ordinamento, carrello, lettura/scrittura del catalogo) e un test end-to-end (`TestE2E`) che percorre l'intero flusso, compresa l'esecuzione di `App.main`. Si eseguono con `mvn test`.

### CI

La pipeline GitLab (`.gitlab-ci.yml`) ha tre stage: `build` compila, `test` esegue i test JUnit e pubblica i report, `package` costruisce il jar eseguibile `target/bottega-po.jar` (con `Main-Class` impostato su `it.polito.po.App`) e lo rende scaricabile come artifact insieme a `data/catalogo.csv`. In locale: `mvn package` e poi `java -jar target/bottega-po.jar` dalla cartella del progetto.
