package it.polito.letterboxd;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestLetterboxd {

    @Test
    public void r1CatalogAndUsers() throws Exception {
        LetterboxdDB db = new LetterboxdDB();
        Movie movie = new Movie("Example", 2024, 90,
                List.of(new Director("Director")), List.of(new Actor("Actor")),
                Set.of(Genre.DRAMA));
        assertEquals(1, db.addMovie(movie), "R1: catalog should contain one movie");
        assertEquals(1, db.addUser("mia"), "R1: registering Mia should return one user");
        db.addUser("leo");
        assertThrows(LBException.class, () -> db.addUser("mia"),
                "R1: a duplicate username must be rejected");
        assertThrows(LBException.class, () -> db.addMovie(new Movie("Example", 2025, 95, List.of(), List.of(), Set.of(Genre.DRAMA))),
                "R1: a duplicate movie title must be rejected");

        db.addToWatchlist("mia", "Example");
        db.addToWatchlist("mia", "Example");
        assertEquals(Set.of(movie), db.getWatchlist("mia"),
                "R1: adding a movie twice must not duplicate it in the watchlist");
        assertThrows(LBException.class, () -> db.addReview("mia", "Example", 4, "Good"),
                "R1: a movie must be watched before it can be reviewed");

        db.markAsWatched("mia", "Example");
        assertEquals(Set.of(movie), db.getWatched("mia"),
                "R1: marking a movie as watched must add it to the diary");
        assertTrue(db.getWatchlist("mia").isEmpty(),
                "R1: marking a movie as watched must remove it from the watchlist");
        assertTrue(db.getWatched("leo").isEmpty(),
                "R1: Mia's diary must not affect Leo's diary");
        assertThrows(LBException.class, () -> db.addReview("mia", "Example", 3.2, "Invalid"),
                "R1: ratings must be in half-star increments");
        assertDoesNotThrow(() -> db.addReview("mia", "Example", 4.5, "Good"),
                "R1: a valid review of a watched movie must be accepted");
    }

    @Test
    public void r1bCsvImport() throws Exception {
        LetterboxdDB db = CsvLoader.load();
        assertEquals(5, db.getWatched("mia").size(),
                "R1b: letterboxd.csv should import five watched movies for Mia");
        assertEquals(7, db.getWatchlist("mia").size(),
                "R1b: letterboxd.csv should import seven watchlist movies for Mia");
        assertTrue(db.getWatched("newbie").isEmpty(),
                "R1b: letterboxd.csv should register users even without watched movies");
        Movie movie = db.getWatched("mia").stream()
                .filter(m -> m.getTitle().equals("La La Land")).findFirst()
                .orElseThrow(() -> new AssertionError("R1b: La La Land is missing from Mia's diary"));
        assertEquals("La La Land", movie.getTitle(), "R1b: movie title was not parsed correctly");
        assertEquals(128, movie.getRuntime(), "R1b: movie runtime was not parsed correctly");
        assertEquals(List.of(new Director("Damien Chazelle")), movie.getDirectors(),
                "R1b: director field was not parsed correctly");
        assertEquals(List.of(new Actor("Emma Stone"), new Actor("Ryan Gosling"), new Actor("John Legend")),
                movie.getCast(), "R1b: split the cast field into individual actors");
        assertEquals(Set.of(Genre.ROMANCE, Genre.MUSIC, Genre.DRAMA), movie.getGenres(),
                "R1b: split the genres field into individual Genre values");
    }

    @Test
    public void r2Search() throws Exception {
        LetterboxdDB db = CsvLoader.load();
        assertEquals(List.of("Kill Bill: Vol. 1", "Kill Bill: Vol. 2"), titles(db.searchByTitle("kILL bILL")),
                "R2: searchByTitle must be case-insensitive and sort by title");
        assertEquals(List.of("Flow", "The Wild Robot", "Spider-Man: Across the Spider-Verse", "Spider-Man: Into the Spider-Verse"), titles(db.moviesByGenre(Genre.ANIMATION)),
                "R2: moviesByGenre must return only animation movies, newest first");
        assertEquals(List.of("Flow", "Barbie"), titles(db.shortWatchlist("mia", 115)),
                "R2: shortWatchlist must return Mia's movies up to 115 minutes, shortest first");
    }

    @Test
    public void r3PersonalStatistics() throws Exception {
        LetterboxdDB db = CsvLoader.load();
        assertEquals(542, db.totalWatchedMinutes("mia"),
                "R3: totalWatchedMinutes must sum the runtime of Mia's five watched movies");
        assertEquals(4.6, db.averageRating("mia").orElse(Double.NaN), 1e-9,
                "R3: averageRating must use Mia's five imported ratings");
        assertEquals(4.5, db.averageRating("noah").orElse(Double.NaN), 1e-9,
                "R3: Noah's unrated movie must not contribute to his average rating");
        assertTrue(db.averageRating("newbie").isEmpty(),
                "R3: a user without reviews must have an empty OptionalDouble");
        assertEquals(List.of("La La Land", "Spider-Man: Into the Spider-Verse", "Kill Bill: Vol. 1"), titles(db.topRatedMovies("mia", 3)),
                "R3: topRatedMovies must sort by decreasing rating, then by title, and limit to three");
        db.addReview("mia", "La La Land", 4, "Updated review");
        assertEquals(4.4, db.averageRating("mia").orElse(Double.NaN), 1e-9,
                "R3: a new review for the same user and movie must replace the previous rating");
    }

    @Test
    public void r4CommunityStatistics() throws Exception {
        LetterboxdDB db = CsvLoader.load();
        List<String> actors = db.watchedActors("leo").stream().map(Actor::getName).toList();
        assertEquals(1L, actors.stream().filter("Uma Thurman"::equals).count(),
                "R4: Uma Thurman must appear once even though Leo watched both Kill Bill films");
        assertEquals(actors.stream().distinct().sorted().toList(), actors,
                "R4: watchedActors must return unique actors sorted by name");
        assertEquals(Map.of(Genre.ACTION, 2L, Genre.CRIME, 1L, Genre.ROMANCE, 1L,
                Genre.MUSIC, 2L, Genre.DRAMA, 2L, Genre.COMEDY, 2L,
                Genre.ANIMATION, 1L, Genre.ADVENTURE, 1L), db.watchedMoviesByGenre("mia"),
                "R4: count each watched movie once for each of its genres");
        Map<Movie, Double> ratings = db.averageRatingsByMovie();
        Movie killBill = db.searchByTitle("Kill Bill: Vol. 1").getFirst();
        assertEquals(4.75, ratings.getOrDefault(killBill, Double.NaN), 1e-9,
                "R4: Kill Bill Vol. 1 must average Mia's 4.5 and Leo's 5 stars");
    }

    @Test
    public void r5RecommendationsAndStatistics() throws Exception {
        LetterboxdDB db = CsvLoader.load();
        assertEquals(List.of("Spider-Man: Across the Spider-Verse", "Barbie", "Flow", "Kill Bill: Vol. 2"), titles(db.recommendFromWatchlist("mia", 4)),
                "R5: rank Mia's watchlist by decreasing genre overlap, then by title");
        assertTrue(db.recommendFromWatchlist("newbie", 5).isEmpty(),
                "R5: a user without highly rated movies must receive no recommendations");
        assertEquals(Map.of(new Director("Quentin Tarantino"), 2L,
                new Director("Denis Villeneuve"), 2L,
                new Director("Bob Persichetti"), 1L, new Director("Peter Ramsey"), 1L,
                new Director("Rodney Rothman"), 1L, new Director("Joaquim Dos Santos"), 1L,
                new Director("Kemp Powers"), 1L, new Director("Justin K. Thompson"), 1L),
                db.watchedMoviesByDirector("leo"),
                "R5: count watched movies for every director, including all co-directors");
        assertEquals(List.of("Sinners", "Spider-Man: Across the Spider-Verse", "Challengers", "Dune: Part Two"), titles(db.mostWatchlistedMovies(4)),
                "R5: rank films by number of user watchlists, then title");
    }

    private static List<String> titles(List<Movie> movies) {
        return movies.stream().map(Movie::getTitle).toList();
    }
}
