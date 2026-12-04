package it.polito.letterboxd;

import java.util.List;
import java.util.Set;

public final class Movie implements Comparable<Movie> {
    private final String title;
    private final int year, runtime;
    private final List<Director> directors;
    private final List<Actor> cast;
    private final Set<Genre> genres;

    public Movie(String title, int year, int runtime,
                 List<Director> directors, List<Actor> cast, Set<Genre> genres) {
        this.title = title;
        this.year = year;
        this.runtime = runtime;
        this.directors = List.copyOf(directors);
        this.cast = List.copyOf(cast);
        this.genres = Set.copyOf(genres);
    }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public int getRuntime() { return runtime; }
    public List<Director> getDirectors() { return directors; }
    public List<Actor> getCast() { return cast; }
    public Set<Genre> getGenres() { return genres; }
    @Override
    public int compareTo(Movie other) {
        return title.compareTo(other.title);
    }

    @Override public boolean equals(Object other) {
        return other instanceof Movie movie && title.equals(movie.title);
    }
    @Override public int hashCode() { return title.hashCode(); }
    @Override public String toString() { return title + " (" + year + ")"; }
}
