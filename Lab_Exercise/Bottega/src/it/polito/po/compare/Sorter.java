package it.polito.po.compare;

import java.util.List;

public class Sorter{

    public static <T> void ordina (List<T> elementi, Comparator<T> c){
        if (elementi == null || c == null){
            return;
        }

        for (int i = 0; i < elementi.size()-1; i++){
            int max = i;
            for (int j = i+1; j < elementi.size(); j++){
                if (c.compare (elementi.get(i), elementi.get(j)) > 0){
                    max = j;
                }
            }
            if (max != i){
                T temp = elementi.get(i);
                elementi.set(i, elementi.get(max));
                elementi.set(max, temp);
            }
        }
    }
}
