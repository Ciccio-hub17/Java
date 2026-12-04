package it.polito.letterboxd;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CsvLoader {
    public static LetterboxdDB load() throws IOException, LBException {
         LetterboxdDB db = new LetterboxdDB();

        try (Stream<String> lines = Files.lines(Path.of("data", "letterboxd.csv"))) {
            lines.filter(line -> !line.isBlank())
                .map(line -> line.split(";", -1))
                .forEachOrdered(row -> {
                    try {
                        switch (row[0]) {
                            case "U" -> db.addUser(row[1]);
                            case "M" -> db.addMovie(new Movie(
                                row[1], Integer.parseInt(row[2]), Integer.parseInt(row[3]),
                                Arrays.stream(row[4].split("\\|")).filter(s -> !s.isEmpty())
                                    .map(Director::new).toList(),
                                Arrays.stream(row[5].split("\\|")).filter(s -> !s.isEmpty())
                                    .map(Actor::new).toList(),
                                Arrays.stream(row[6].split("\\|")).filter(s -> !s.isEmpty())
                                    .map(Genre::valueOf).collect(Collectors.toSet())));
                            case "D" -> {
                                if (row[3].equals("WATCHED"))
                                    db.markAsWatched(row[1], row[2]);
                                else
                                    db.addToWatchlist(row[1], row[2]);
                            }
                            case "R" -> db.addReview(row[1], row[2],
                                Double.parseDouble(row[3]), row[4]);
                            default -> throw new IllegalArgumentException("Unknown record type: " + row[0]);
                        }
                    } catch (LBException e) {
                        throw new IllegalArgumentException("Invalid CSV record: " + String.join(";", row), e);
                    }
                });
        }
        return db;
    }
}
