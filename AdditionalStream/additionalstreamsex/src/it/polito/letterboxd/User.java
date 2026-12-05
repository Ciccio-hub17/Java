package it.polito.letterboxd;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class User {
    private final String username;

    private Set<Movie> watched = new HashSet<>();
    private Set<Movie> watchlist = new HashSet<>();
    private Map<String, Review> reviews = new HashMap<>();

    public int addToWatchlist (Movie movie){
        if (!watched.contains(movie)){
            watchlist.add(movie);
        }
        return watchlist.size();
    }

    public int markAsWatched (Movie movie){
        if (watchlist.contains(movie)){
            watchlist.remove(movie);
        }
        watched.add(movie);
        return watched.size();
    }

    public void addReview (Movie movie, Review review) throws LBException{
        if (!watched.contains(movie)){
            throw new LBException("You can't do a review of a movie that you didn't see");
        }
        reviews.put(movie.getTitle(), review);
    }

    public Set<Movie> getWatched (){
        return watched;
    }

    public Set<Movie> getWatchlist (){
        return watchlist;
    }

    public Map<String, Review> getReviews(){
        return reviews;
    }

    public User(String username) { this.username = username; }
    public String getUsername() { return username; }
    @Override public boolean equals(Object other) {
        return other instanceof User user && username.equals(user.username);
    }
    @Override public int hashCode() { return username.hashCode(); }
    @Override public String toString() { return username; }
}
