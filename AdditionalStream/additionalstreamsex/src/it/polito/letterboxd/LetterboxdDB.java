package it.polito.letterboxd;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class LetterboxdDB {
    // TODO R1: choose and initialize your own data structures.
    // You may add private helpers and private nested classes.
    private Map<String, Movie> movies = new HashMap<>();
    private Map<String, User> users = new HashMap<>();

    // ---------------- R1 ----------------

    /** Register a movie; return catalog size. */
    public int addMovie(Movie movie) throws LBException {
        if (movies.containsKey(movie.getTitle())){
            throw new LBException("Duplicate movie");
        }
        movies.put(movie.getTitle(), movie);
        return movies.size();
    }

    /** Register a username; return number of users. */
    public int addUser(String username) throws LBException {
        if (users.containsKey(username)){
            throw new LBException("Duplicate user");
        }
        users.put(username, new User (username));
        return users.size();
    }

    /** Add an unwatched movie; return watchlist size. */
    public int addToWatchlist(String username, String title) throws LBException {
        if (!users.containsKey(username) || !movies.containsKey(title)){
            throw new LBException("Film or user don't exist");
        }
        return users.get(username).addToWatchlist(movies.get(title));
    }

    /** Mark a movie as watched and remove it from the watchlist; return watched count. */
    public int markAsWatched(String username, String title) throws LBException {
        if (!users.containsKey(username) || !movies.containsKey(title)){
            throw new LBException("Film or user don't exist");
        }
        return users.get(username).markAsWatched(movies.get(title));
    }

    /** Create or replace a review for a watched movie. */
    public void addReview(String username, String title, double rating, String text) throws LBException {
        if (!users.containsKey(username) || !movies.containsKey(title) || rating < 0.5 || rating > 5 || (rating % 0.5) != 0){
            throw new LBException("Film doesn't exist or user dowsn't exist or rating is out of bounds");
        }
        users.get(username).addReview(movies.get(title), new Review(users.get(username), movies.get(title), rating, text));

    }

    /** Return the user's watched movies. */
    public Set<Movie> getWatched(String username) throws LBException {
        return users.get(username).getWatched();
    }

    /** Return the user's watchlist. */
    public Set<Movie> getWatchlist(String username) throws LBException {
        return users.get(username).getWatchlist();
    }

    // ---------------- R2 ----------------

    /** Find movies by case-insensitive title substring. */
    public List<Movie> searchByTitle(String keyword) {
        return movies.entrySet().stream()
                .map(entry -> entry.getValue())
                .filter (movie -> movie.getTitle().toLowerCase().contains(keyword.toLowerCase())).toList();
    }

    /** Find movies by genre, newest first. */
    public List<Movie> moviesByGenre(Genre genre) {
        return movies.entrySet().stream()
                .map(entry -> entry.getValue())
                .filter (movie -> movie.getGenres().contains(genre))
                .sorted(Comparator.comparing(Movie::getYear).reversed()
                .thenComparing(movie -> movie.getTitle())).toList();
    }

    /** Find short movies in one user’s watchlist. */
    public List<Movie> shortWatchlist(String username, int maxMinutes) throws LBException {
        return users.get(username).getWatchlist().stream()
                .filter(movie -> movie.getRuntime() <= maxMinutes)
                .sorted(Comparator.comparing(Movie::getRuntime).
                thenComparing(movie -> movie.getTitle())).toList();
    }

    // ---------------- R3 ----------------

    /** Sum the runtimes of distinct watched movies. */
    public int totalWatchedMinutes(String username) throws LBException {
        if (users.get(username).getWatched().isEmpty()){
            return 0;
        }
        return users.get(username).getWatched().stream()
                .collect (Collectors.summingInt(movie -> movie.getRuntime()));
    }

    /** Average one user’s existing ratings. */
    public OptionalDouble averageRating(String username) throws LBException {
        if (users.get(username).getReviews().isEmpty()){
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(users.get(username).getReviews()
                .entrySet().stream()
                .collect(Collectors.averagingDouble(entry -> entry.getValue().getRating())));
    }

    /** Return up to n of a user’s highest-rated movies. */
    public List<Movie> topRatedMovies(String username, int n) throws LBException {
        if (n == 0 || users.get(username).getReviews().isEmpty()){
            return new ArrayList<>();
        }
        return users.get(username).getReviews().entrySet()
                .stream().map(entry -> entry.getValue())
                .sorted(Comparator.comparing(Review::getRating).reversed().thenComparing(r -> r.getMovie().getTitle())).
                map(r -> r.getMovie()).limit(n).toList();
    }

    // ---------------- R4 ----------------

    /** Return distinct actors in a user’s watched movies, by name. */
    public List<Actor> watchedActors(String username) throws LBException {
        return users.get(username).getWatched().stream()
                .flatMap(m -> m.getCast().stream())
                .distinct().sorted(Comparator.comparing(Actor::getName)).toList();
    }

    /** Count watched movies by genre. */
    public Map<Genre, Long> watchedMoviesByGenre(String username) throws LBException {
        return users.get(username).getWatched()
                .stream().flatMap(m -> m.getGenres().stream()).
                collect(Collectors.groupingBy(g -> g, Collectors.counting()));
    }

    /** Compute the community average for every reviewed movie. */
    public Map<Movie, Double> averageRatingsByMovie() {
        return users.entrySet().stream()
                .map (entry -> entry.getValue()).
                flatMap(u -> u.getReviews().entrySet().stream().map(entry -> entry.getValue()))
                .collect(Collectors.groupingBy(r -> r.getMovie(), Collectors.averagingDouble(r -> r.getRating())));
    }

    // ---------------- R5 ----------------

    private Integer score (Movie m, Set<Genre> genres){
        Integer sum = 0;
        for (Genre g : m.getGenres()){
            if (genres.contains(g)){
                sum++;
            }
        }
        return sum;
    }

    /** Rank watchlist movies by overlap with genres of highly rated movies. */
    public List<Movie> recommendFromWatchlist(String username, int n) throws LBException {
        if (n == 0){
            return new ArrayList<>();
        }
        Set<Genre> favouriteGenres = users.get(username).getReviews()
                                        .entrySet().stream()
                                        .filter(e -> e.getValue().getRating() >= 4)
                                        .flatMap(e -> e.getValue().getMovie().getGenres().stream())
                                        .collect(Collectors.toSet());
        return users.get(username).getWatchlist()
                .stream()
                .filter(m -> score(m, favouriteGenres) > 0)
                .sorted(Comparator.comparingInt((Movie m) -> score(m, favouriteGenres)).reversed().thenComparing(Movie::getTitle))
                .limit(n).toList();
    }

    /** Count watched movies by director (including co-directors). */
    public Map<Director, Long> watchedMoviesByDirector(String username) throws LBException {
        return users.get(username).getWatched().stream()
                .flatMap(m -> m.getDirectors().stream())
                .collect(Collectors.groupingBy(d -> d, Collectors.counting()));
    }

    /** Rank movies by number of user watchlists. */
    public List<Movie> mostWatchlistedMovies(int n) {
        Map<Movie, Long> count = users.entrySet().stream()
                                .map(e -> e.getValue())
                                .flatMap(u -> u.getWatchlist().stream())
                                .collect (Collectors.groupingBy(m -> m, Collectors.counting()));

        return count.entrySet().stream().sorted(Map.Entry.<Movie, Long>comparingByValue().reversed().thenComparing(e -> e.getKey().getTitle()))
                .map(e -> e.getKey()).limit(n).toList();
    }
}
