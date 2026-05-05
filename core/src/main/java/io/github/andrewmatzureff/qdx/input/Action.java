package io.github.andrewmatzureff.qdx.input;

public record Action<T> (Command command, T data) {}
