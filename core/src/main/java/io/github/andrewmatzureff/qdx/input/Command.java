package io.github.andrewmatzureff.qdx.input;

import com.badlogic.gdx.math.Vector2;
import lombok.Getter;

import java.util.Optional;

public enum Command {
    INIT_SELECTION(Vector2.class),
    SELECT(Vector2.class),
    FOCUS(Vector2.class),
    COMMIT(Vector2.class),
    CANCEL(Vector2.class);

    @Getter
    private final Class<?> datatype;

    Command(Class<?> datatype) {
        this.datatype = datatype == null ? Void.class : datatype;
    }

    Command() {
        this(null);
    }

//    public <T> Class<T> datatype() {
//        return switch (this) {
//            case INIT_SELECTION -> INIT_SELECTION.datatype
//        }
//    }
    public <T> boolean appliesTo(Class<T> clazz) {
        return clazz.isAssignableFrom(datatype);
    }
}

//public sealed interface Command<T> permits Command.Select, Command.Commit, Command.Cancel {
//    Class<T> datatype();
//
//    default boolean appliesTo(Class<?> clazz) {
//        return clazz.isAssignableFrom(datatype());
//    }
//
//    record Select(Class<Vector2> datatype) implements Command<Vector2> {}
//    record Commit(Class<Vector2> datatype) implements Command<Vector2> {}
//    record Cancel(Class<Vector2> datatype) implements Command<Vector2> {}
//
//    Select SELECT = new Select(Vector2.class);
//    Commit COMMIT = new Commit(Vector2.class);
//    Cancel CANCEL = new Cancel(Vector2.class);
////    SELECT(Vector2.class), COMMIT(Vector2.class), CANCEL(Vector2.class);
////
////    private final Class<?> datatype;
////
////    Command(Class<?> datatype) {
////        this.datatype = datatype;
////    }
////
////    public <T> boolean appliesTo(Class<T> clazz) {
////        return clazz.isAssignableFrom(datatype);
////    }
//}

//public record Command<T> (Class<T> datatype) {
//    public static final Command<Vector2> SELECT = new Command<>(Vector2.class);
//    public static final Command<Vector2> COMMIT = new Command<>(Vector2.class);
//    public static final Command<Vector2> CANCEL = new Command<>(Vector2.class);
//}
