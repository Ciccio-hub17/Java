package it.polito.po.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import it.polito.po.exceptions.ArgomentoNonValidoException;
import it.polito.po.exceptions.CarrelloException;
import it.polito.po.exceptions.ProdottoNonTrovatoException;
import it.polito.po.exceptions.ProdottoNonValidoException;
import it.polito.po.sconti.Sconto;

public class Carrello {
    private List<Prodotto> products = new ArrayList<> ();
    private int elements = 0;

    public void aggiungi(Prodotto p) throws ArgomentoNonValidoException, ProdottoNonValidoException{
        if (p == null){
            throw new ArgomentoNonValidoException("Argomento non valido, elemento nullo");
        }
        if (products.contains(p)){
            throw new ProdottoNonValidoException("Argomento esistente già", p);
        }
        products.add(p);
        elements++;
    }

    public void rimuovi (Prodotto p)throws ArgomentoNonValidoException, ProdottoNonTrovatoException{
        if (p == null){
            throw new ArgomentoNonValidoException("Argomento non valido");
        }
        if (!products.contains(p)){
            throw new ProdottoNonTrovatoException("Prodotto non trovato", p);
        }
        products.remove(p);
        elements--;
    }

    public int getSize (){
        return elements;
    }

    public Prodotto getItem (int index){
        return products.get(index);
    }

    public List<Prodotto> getItems (){
        return Collections.unmodifiableList(products);
    }

    public List<Prodotto> toList (){
        return List.copyOf(products);
    }

    public double getTotale (){
        double sum = 0;
        for (Prodotto p : products){
            sum += p.getPrezzoLordo();
        }
        return Math.round(sum*100)/100;
    }

    public double totaleConSconto (Sconto s1){
        if (s1 != null)
            s1.applica(this.getTotale());
        return getTotale();
    }

    public double totaleConSconti (Sconto s1, Sconto s2){
        double imp1 = getTotale();
        if (s1 != null){
            imp1 = s1.applica(getTotale());
        }
        if (s2 != null)
           return s2.applica(imp1);
        return imp1;
    }

    public void salvaScontrino (Path file)throws IOException{
        
        try (BufferedWriter writer = Files.newBufferedWriter(file)){
            writer.write ("=== Scontrino Bottega PO ===");
            writer.newLine();
            double tot = 0;
            for (Prodotto p : products){
                tot += p.getPrezzoLordo();
                writer.write (String.format ("%-08s%-30s%10.2f", p.getId(), p.getNome(), p.getPrezzoLordo()));
                writer.newLine();
            }
            writer.write (String.format("%38s%10.2f", "TOTALE", tot));
            writer.newLine();
        } 
    }


}
