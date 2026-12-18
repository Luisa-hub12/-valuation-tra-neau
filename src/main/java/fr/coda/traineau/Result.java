package fr.coda.traineau;

public sealed interface Result<T, E> permits Result.Ok, Result.Err {
    record Ok<T, E>(T valeur) implements Result<T, E> {}
    record Err<T, E>(E erreur) implements Result<T, E> {}
}