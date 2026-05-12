package io.github.andrewmatzureff.qdx.util;

import io.github.andrewmatzureff.qdx.input.Command;

import java.util.*;

import static java.util.function.Predicate.not;

public class ConcurrentCommandQueue {
    private final Map<Integer, Object> queuedData = new HashMap<>();
    private final List<Command> queuedCommands = new LinkedList<>();
    private final Map<Integer, Object> pendingData = new HashMap<>();
    private final List<Command> pendingCommands = new LinkedList<>();
    private int batchSize = 0;

    public void add(Command command, Object data) {
        synchronized (queuedCommands) {
            if (!command.appliesTo(data.getClass())) throw new RuntimeException(
                "Given data (%s) does not conform to the command spec: %s(%s)."
                    .formatted(data, command, command.getClass().getSimpleName()));
            queuedData.put(Objects.hash(command, queuedCommands.size()), data);
            queuedCommands.add(command);
        }
    }

    public <T> T next(Class<T> clazz) {
        if (!hasPending())
            throw new IllegalStateException("Tried to poll the next command while no commands are currently pending!");
        return Optional.of(pendingData)
            .map(data -> data.remove(Objects.hash(pendingCommands.removeFirst(), batchSize - 1 - pendingCommands.size())))
            .map(clazz::cast)
            .orElse(null);
    }

    public Command next() {
        final var command = peek();
        command.map(Command::getDatatype)
            .ifPresentOrElse(this::next, () -> next(Void.class));
        return command.orElse(null);
    }

    public Optional<Command> peek() {
        return Optional.of(pendingCommands)
            .filter(not(List::isEmpty))
            .map(List::getFirst);
    }

    public void flush() {
        synchronized (queuedCommands) {
            if (hasPending())
                throw new IllegalStateException("Tried to flush the command queue while commands are still pending!");

            pendingCommands.addAll(queuedCommands);
            pendingData.putAll(queuedData);
            queuedCommands.clear();
            queuedData.clear();
            batchSize = pendingCommands.size();
        }
    }

    private boolean hasPending() {
        final RuntimeException e = checkInvalidPendingState();
        if (e == null) return !pendingCommands.isEmpty();
        else throw e;
    }

    private IllegalStateException checkInvalidPendingState() {
        return pendingCommands.size() == pendingData.size()
            ? null
            : new IllegalStateException("The sets of 'pending commands' and 'pending data' must maintain the same cardinality across time. The contents of these sets should correspond 1:1 at any given moment between mutative transactions.");
    }
}
