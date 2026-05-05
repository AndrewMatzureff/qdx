package io.github.andrewmatzureff.qdx.input;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import io.github.andrewmatzureff.qdx.component.QDXBoardInput;

import java.util.Arrays;
import java.util.Objects;

import static io.github.andrewmatzureff.qdx.input.Command.SELECT;

public class MouseController extends InputAdapter {
    private final ImmutableArray<Entity> entities;

    public MouseController(Engine engine) {
        this.entities = engine.getEntitiesFor(Family.all(QDXBoardInput.class).get());
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        Arrays.stream(entities.toArray())
            .map(QDXBoardInput.MAPPER::get)
            .filter(Objects::nonNull)
            .forEach(input -> input.add(SELECT, new Vector2(screenX, screenY)));
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }
}
