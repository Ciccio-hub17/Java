package it.polito.letterboxd;

public class App {
    public static void main(String[] args) throws Exception {
        LetterboxdDB db = CsvLoader.load();

        System.out.println("Mia's watched movies: " + db.getWatched("mia"));
        System.out.println("Mia's watchlist: " + db.getWatchlist("mia"));
    }
}
