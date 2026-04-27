package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;

public record QDXTransform(
    Vector2 position,
    int z,
    Vector2 size,
    Vector2 scale,
    float rotationDeg
) implements Component, Comparable<QDXTransform> {
    public static final ComponentMapper<QDXTransform> MAPPER = ComponentMapper.getFor(QDXTransform.class);

    @Override
    public int compareTo(QDXTransform other) {
        if (z != other.z) return Float.compare(z, other.z);
        if (position.y != other.position.y) return Float.compare(position.y, other.position.y);
        return Float.compare(position.x, other.position.x);
    }
}
