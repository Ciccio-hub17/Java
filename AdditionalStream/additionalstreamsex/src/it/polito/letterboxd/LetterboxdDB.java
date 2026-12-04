package it.polito.letterboxd;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class LetterboxdDB {
    // TODO R1: choose and initialize your own data structures.
    // You may add private helpers and private nested classes.

    // ---------------- R1 ----------------

    /** Register a movie; return catalog size. */
    public int addMovie(Movie movie) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    /** Register a username; return number of users. */
    public int addUser(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    /** Add an unwatched movie; return watchlist size. */
    public int addToWatchlist(String username, String title) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    /** Mark a movie as watched and remove it from the watchlist; return watched count. */
    public int markAsWatched(String username, String title) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    /** Create or replace a review for a watched movie. */
    public void addReview(String username, String title, double rating, String text) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    /** Return the user's watched movies. */
    public Set<Movie> getWatched(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    /** Return the user's watchlist. */
    public Set<Movie> getWatchlist(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R1");
    }

    // ---------------- R2 ----------------

    /** Find movies by case-insensitive title substring. */
    public List<Movie> searchByTitle(String keyword) {
        throw new UnsupportedOperationException("TODO R2");
    }

    /** Find movies by genre, newest first. */
    public List<Movie> moviesByGenre(Genre genre) {
        throw new UnsupportedOperationException("TODO R2");
    }

    /** Find short movies in one user’s watchlist. */
    public List<Movie> shortWatchlist(String username, int maxMinutes) throws LBException {
        throw new UnsupportedOperationException("TODO R2");
    }

    // ---------------- R3 ----------------

    /** Sum the runtimes of distinct watched movies. */
    public int totalWatchedMinutes(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R3");
    }

    /** Average one user’s existing ratings. */
    public OptionalDouble averageRating(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R3");
    }

    /** Return up to n of a user’s highest-rated movies. */
    public List<Movie> topRatedMovies(String username, int n) throws LBException {
        throw new UnsupportedOperationException("TODO R3");
    }

    // ---------------- R4 ----------------

    /** Return distinct actors in a user’s watched movies, by name. */
    public List<Actor> watchedActors(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R4");
    }

    /** Count watched movies by genre. */
    public Map<Genre, Long> watchedMoviesByGenre(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R4");
    }

    /** Compute the community average for every reviewed movie. */
    public Map<Movie, Double> averageRatingsByMovie() {
        throw new UnsupportedOperationException("TODO R4");
    }

    // ---------------- R5 ----------------

    /** Rank watchlist movies by overlap with genres of highly rated movies. */
    public List<Movie> recommendFromWatchlist(String username, int n) throws LBException {
        throw new UnsupportedOperationException("TODO R5");
    }

    /** Count watched movies by director (including co-directors). */
    public Map<Director, Long> watchedMoviesByDirector(String username) throws LBException {
        throw new UnsupportedOperationException("TODO R5");
    }

    /** Rank movies by number of user watchlists. */
    public List<Movie> mostWatchlistedMovies(int n) {
        throw new UnsupportedOperationException("TODO R5");
    }
}
