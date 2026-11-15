package it.polito.po.compare;

public interface Comparator<T> {
    public int compare (T a, T b);

    default Comparator<T> inverso (){
        return (a, b) -> compare(b, a);
    }
}
