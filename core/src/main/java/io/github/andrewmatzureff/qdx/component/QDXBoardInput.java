package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;
import io.github.andrewmatzureff.qdx.input.Command;
import io.github.andrewmatzureff.qdx.util.ConcurrentCommandQueue;

import java.util.*;

public class QDXBoardInput implements Component {
    public static ComponentMapper<QDXBoardInput> MAPPER = ComponentMapper.getFor(QDXBoardInput.class);

//    private QDXBoard.Cell focus = null;
//    private QDXBoard.Cell initial = null;
//    private Set<QDXBoard.Cell> selection = null;
//    private Vector2 currentPosition = new Vector2();
//    private Vector2 selectedPosition = new Vector2();
//    private Vector2 committedPosition = new Vector2();
//    private List<Vector2> markedPositions = new ArrayList<>(); // TODO: use a vector pool

//    private final Map<Integer, Object> queuedData = new HashMap<>();
//    private final List<Command<?>> queuedCommands = new ArrayList<>();
//    private final Map<Integer, Object> pendingData = new HashMap<>();
//    private final List<Command<?>> pendingCommands = new ArrayList<>();
    private final ConcurrentCommandQueue commands = new ConcurrentCommandQueue();
    private Vector2 currentPosition = new Vector2();
    private Vector2 selectedPosition = new Vector2();

    public QDXBoardInput() {
//        this.pressedCommands = new ArrayList<>();
//        this.releasedCommands = new ArrayList<>();
    }

    public void add(Command command, Object data) {
//        System.out.printf("add(%s,%s)%n", command, data);
        commands.add(command, data);
    }

    public <T> T next(Class<T> clazz) {
        return commands.next(clazz);
    }

    public Command next() {
        return commands.next();
    }

    public Optional<Command> peek() {
        return commands.peek();
    }

    public void flush() {
        commands.flush();
    }

//    public List<Command> getPressedCommands() {
//        return pressedCommands;
//    }
//
//    public List<Command> getReleasedCommands() {
//        return releasedCommands;
//    }
}
