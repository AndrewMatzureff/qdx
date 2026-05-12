package io.github.andrewmatzureff.qdx.util;

import com.badlogic.gdx.math.Vector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Vector4;

public sealed interface Tuple {
    static <T extends Tuple> T of(int...values) {
        return (T) switch (values.length) {
            case 1 -> new Int1(values[0]);
            case 2 -> new Int2(values[0], values[1]);
            case 3 -> new Int3(values[0], values[1], values[2]);
            case 4 -> new Int4(values[0], values[1], values[2], values[3]);
            default -> throw new IllegalArgumentException("Unsupported Tuple length: " + values.length);
        };
    }

    static <T extends Tuple> T of(Vector<?> vector) {
        return (T) switch (vector) {
            case Vector2 v -> new Int2((int) v.x, (int) v.y);
            case Vector3 v -> new Int3((int) v.x, (int) v.y, (int) v.z);
            case Vector4 v -> new Int4((int) v.x, (int) v.y, (int) v.z, (int) v.w);
            default -> throw new IllegalArgumentException("Unsupported Vector type: " + vector);
        };
    }

    record Int1(int x) implements Tuple {}
    record Int2(int x, int y) implements Tuple {}
    record Int3(int x, int y, int z) implements Tuple {}
    record Int4(int x, int y, int z, int w) implements Tuple {}
}
