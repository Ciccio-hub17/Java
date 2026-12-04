package it.polito.letterboxd;

public final class Review {
    private final User user;
    private final Movie movie;
    private final double rating;
    private final String text;
    public Review(User user, Movie movie, double rating, String text) {
        this.user = user;
        this.movie = movie;
        this.rating = rating;
        this.text = text;
    }
    public User getUser() { return user; }
    public Movie getMovie() { return movie; }
    public double getRating() { return rating; }
    public String getText() { return text; }
}
