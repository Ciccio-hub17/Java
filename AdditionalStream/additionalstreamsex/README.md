Letterboxd Database
===================

Write a program to support the management of a simplified Letterboxd-inspired movie database. Users can discover films, keep a diary of watched movies, maintain a watchlist, write reviews and receive recommendations. The focus of the laboratory is the Java Collections Framework and Stream API (Java 25).

Classes are located in the `it.polito.letterboxd` package; the main application logic is in `LetterboxdDB`. The `App` class contains a short `main` method showing how to load and use the database. `TestLetterboxd` contains six JUnit 5 tests, one per requirement.

The `Movie`, `Actor`, `Director`, `Review`, `Genre` and `LBException` classes are provided, along with a basic `User` class. Complete `LetterboxdDB`, `User` and `CsvLoader`. Keep the existing public method signatures. Choose the internal collections yourself and add fields and methods as needed. Each `User` must store their own watched movies, watchlist and reviews; these collections must not be stored in `LetterboxdDB`.

Only implement the requested checks. Exceptions described below are of type `LBException`. Inputs are non-null, movie metadata is valid, and numeric query limits are non-negative. Movie titles, usernames, actor names and director names are case-sensitive and unique within their respective entity types. No separate IDs are used. A movie may have multiple genres, actors and directors, or an empty cast. Movie equality and natural ordering (`Comparable<Movie>`) are based on title. Unless stated otherwise, sort movies by title (Java natural order). Queries must not change database state. No particular iteration order is required for maps or sets.

Use Stream pipelines for R1b and R2–R5 rather than explicit loops. Query pipelines should not mutate external collections. R1 may use ordinary collection operations. No database server, web API or UI is required.

The [JDK documentation](https://oop.polito.it/api/) is located on the local server.

R1: Movie and User Management
-----------------------------

The `addMovie(Movie movie)` method registers a movie and returns the total number of movies. If the title already exists, it throws an `LBException`.

The `addUser(String username)` method registers a new user and returns the number of registered users. If the username already exists, it throws an `LBException`. Initially, the watched collection, watchlist and reviews of a user are empty.

The `addToWatchlist(String username, String title)` method adds an existing, unwatched movie to the user's watchlist and returns the number of movies in that watchlist. Repeated calls and attempts to add an already watched movie have no effect.

The `markAsWatched(String username, String title)` method marks an existing movie as watched, removes it from that user's watchlist if present and returns the number of distinct watched movies. Repeated calls have no effect. Operations on one user must not affect another user.

The `addReview(String username, String title, double rating, String text)` method adds or replaces a user's review. The movie must already have been watched by that user. Ratings must be between 0.5 and 5 inclusive, in increments of 0.5. Otherwise, throw `LBException`. A user may watch a movie without reviewing it; each user can have at most one review for a given movie.

The `getWatched(String username)` and `getWatchlist(String username)` methods return the user's watched movies and watchlist, respectively, as `Set<Movie>` objects.

All R1 operations taking an existing username or movie title throw `LBException` if it does not exist. The same rule applies to queries taking a username in subsequent requirements.

R1b: Importing the CSV database with streams
--------------------------------------------

Implement `CsvLoader.load()` to populate the database from `data/letterboxd.csv`, using the Java `Files` and `Path` APIs and streams. The file format is described below.

R2: Movie Search
----------------

The `searchByTitle(String keyword)` method returns the list of catalog movies whose titles contain the keyword, ignoring case. An empty keyword matches all movies. Results are ordered by title.

The `moviesByGenre(Genre genre)` method returns all catalog movies with the specified genre, sorted by release year in decreasing order, then by title.

The `shortWatchlist(String username, int maxMinutes)` method returns movies in the user's watchlist with a runtime less than or equal to `maxMinutes`. Sort by runtime (ascending), then title.

**Example:** searching for `"kill bill"` returns Kill Bill: Vol. 1 and Kill Bill: Vol. 2. Mia's watchlist filtered to at most 115 minutes returns Flow and Barbie, in this order.

R3: Personal Statistics
-----------------------

The `totalWatchedMinutes(String username)` method returns the sum of runtimes of distinct watched movies. Return zero if no movies have been watched.

The `averageRating(String username)` method returns an `OptionalDouble` representing the average of the user's existing reviews. Return an empty optional if there are no reviews. Unreviewed movies do not contribute to the average.

The `topRatedMovies(String username, int n)` method returns at most `n` movies reviewed by the user. Sort by decreasing rating, then by title. If `n` is zero or no reviews exist, return an empty list.

**Example:** Mia has watched five films (542 minutes), has an average rating of 4.6 and her three highest-rated films are La La Land, Spider-Man: Into the Spider-Verse and Kill Bill: Vol. 1.

R4: Actors and Community Statistics
-----------------------------------

The `watchedActors(String username)` method returns the distinct actors appearing in the movies watched by the user, sorted by actor name. An empty cast contributes no actors.

The `watchedMoviesByGenre(String username)` method returns a map whose key is a genre and whose value is the number of movies of that genre watched by the user (`Map<Genre, Long>`). Each movie contributes once to each of its genres. Omit genres with no watched movies.

The `averageRatingsByMovie()` method returns a `Map<Movie, Double>` whose keys are all movies with at least one review and whose values are the average ratings over all users' current reviews. Movies with no reviews are omitted. An updated review replaces the old rating rather than adding a second rating.

**Example:** Leo has watched both Kill Bill films, but Uma Thurman must appear once in `watchedActors("leo")`. Kill Bill: Vol. 1 has a community average rating of 4.75 (Mia: 4.5; Leo: 5).

R5: Recommendations and additional statistics
--------------------------------------------

The `recommendFromWatchlist(String username, int n)` method recommends at most `n` movies in the user's watchlist. The preferred genres are the union of genres of movies that the user has rated at least 4 stars. Each watchlist movie receives a score equal to the number of its genres belonging to this union. Exclude movies with score zero; sort by decreasing score, then title. Return an empty list if no recommendations exist or `n` is zero.

**Example:** Mia's top four recommendations are Spider-Man: Across the Spider-Verse (3), Barbie (2), Flow (2), and Kill Bill: Vol. 2 (2).

The `watchedMoviesByDirector(String username)` method returns a `Map<Director, Long>` counting watched movies for every represented director, including all co-directors. Count each movie once per director.

The `mostWatchlistedMovies(int n)` method returns up to `n` movies ranked by the number of distinct users whose watchlist contains them. Exclude films not in any watchlist. Sort by count decreasing, then title.

CSV data (provided)
-------------------

The file `data/letterboxd.csv` is UTF-8 encoded and has no header. The first field identifies the record type. Fields are separated by semicolons (`;`); lists within a field are separated by pipes (`|`).

| Type | Fields after the type identifier |
| --- | --- |
| U | username |
| M | title;year;runtime;directors;cast;genres |
| D | username;title;status |
| R | username;title;rating;text |

For example:

```csv
U;mia
M;La La Land;2016;128;Damien Chazelle;Emma Stone|Ryan Gosling|John Legend;ROMANCE|MUSIC|DRAMA
D;mia;La La Land;WATCHED
R;mia;La La Land;5;The ending stays with you
```

Diary status is `WATCHED` or `WATCHLIST`. Users and movies appear before diary entries, and reviews appear last. Assume the file is valid; quoted fields, embedded semicolons and embedded newlines are not supported. An empty cast field represents a movie with no actors. The file contains 25 movies, 6 fictional users, 56 diary entries and 26 fictional reviews. Film metadata is simplified for teaching.
