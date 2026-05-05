package io.github.andrewmatzureff.qdx.util;

import io.github.andrewmatzureff.qdx.input.Command;

import java.util.*;

import static java.util.function.Predicate.not;

public class ConcurrentCommandQueue {
    private final Map<Integer, Object> queuedData = new HashMap<>();
    private final List<Command> queuedCommands = new ArrayList<>();
    private final Map<Integer, Object> pendingData = new HashMap<>();
    private final List<Command> pendingCommands = new ArrayList<>();

    public void add(Command command, Object data) {
        synchronized (queuedCommands) {
            if (!command.appliesTo(data.getClass()))
                throw new RuntimeException("Given data does not conform to command spec.");
            queuedData.put(Objects.hash(command, queuedCommands.size()), data);
            queuedCommands.add(command);
        }
    }

    public <T> T next(Class<T> clazz) {
        return Optional.of(pendingData)
            .map(data -> data.remove(Objects.hash(pendingCommands.removeLast(), pendingCommands.size())))
            .map(clazz::cast)
            .orElse(null);
    }

    public Command next() {
        final var command = peek();

        command.map(Command::getDatatype)
            .ifPresent(this::next);

        return command.orElse(null);
    }

    public Optional<Command> peek() {
        return Optional.of(pendingCommands)
            .filter(not(List::isEmpty))
            .map(List::getLast);
    }

    public void flush() {
        synchronized (queuedCommands) {
            pendingCommands.clear();
            pendingData.clear();
            pendingCommands.addAll(queuedCommands);
            pendingData.putAll(queuedData);
            queuedCommands.clear();
            queuedData.clear();
        }
    }

//    public List<Command> getPressedCommands() {
//        return pressedCommands;
//    }
//
//    public List<Command> getReleasedCommands() {
//        return releasedCommands;
//    }
}
