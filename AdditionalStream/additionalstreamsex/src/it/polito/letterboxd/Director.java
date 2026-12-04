package it.polito.letterboxd;

import java.util.Objects;

public final class Director {
    private final String name;
    public Director(String name) { this.name = Objects.requireNonNull(name); }
    public String getName() { return name; }
    @Override public boolean equals(Object other) {
        return other instanceof Director person && name.equals(person.name);
    }
    @Override public int hashCode() { return name.hashCode(); }
    @Override public String toString() { return name; }
}
