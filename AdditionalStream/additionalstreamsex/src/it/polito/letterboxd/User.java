package it.polito.letterboxd;

public final class User {
    private final String username;

    // TODO R1: choose collections for this user's watched movies, watchlist and reviews.
    // Add fields and methods as needed.

    public User(String username) { this.username = username; }
    public String getUsername() { return username; }
    @Override public boolean equals(Object other) {
        return other instanceof User user && username.equals(user.username);
    }
    @Override public int hashCode() { return username.hashCode(); }
    @Override public String toString() { return username; }
}
