package it.polito.letterboxd;

import java.util.Objects;

public final class Actor {
    private final String name;
    public Actor(String name) { this.name = Objects.requireNonNull(name); }
    public String getName() { return name; }
    @Override public boolean equals(Object other) {
        return other instanceof Actor person && name.equals(person.name);
    }
    @Override public int hashCode() { return name.hashCode(); }
    @Override public String toString() { return name; }
}
