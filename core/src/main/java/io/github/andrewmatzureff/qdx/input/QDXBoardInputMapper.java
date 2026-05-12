package io.github.andrewmatzureff.qdx.input;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import io.github.andrewmatzureff.qdx.component.QDXBoardInput;

import java.util.Arrays;
import java.util.Objects;

import static io.github.andrewmatzureff.qdx.input.Command.*;

public class QDXBoardInputMapper extends InputAdapter {
    private final ImmutableArray<Entity> entities;
    private int lastButton = -1;

    public QDXBoardInputMapper(Engine engine) {
        this.entities = engine.getEntitiesFor(Family.all(QDXBoardInput.class).get());
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        lastButton = button;
        if (button != Input.Buttons.LEFT) return false;
        final Vector2 touch = new Vector2(screenX, screenY);
//        System.out.printf("touchDown(%d,%d,%d,%d))%n", screenX, screenY, pointer, button);
        Arrays.stream(entities.toArray(Entity.class))
            .map(QDXBoardInput.MAPPER::get)
            .filter(Objects::nonNull)
            .peek(input -> input.add(INIT_SELECTION, touch.cpy()))
            .forEach(input -> input.add(SELECT, touch.cpy()));
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) return false;
        final Vector2 touch = new Vector2(screenX, screenY);
        Arrays.stream(entities.toArray(Entity.class))
            .map(QDXBoardInput.MAPPER::get)
            .filter(Objects::nonNull)
            .peek(input -> input.add(SELECT, touch.cpy()))
            .forEach(input -> input.add(COMMIT, touch.cpy()));
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (!Gdx.input.isButtonPressed(Input.Buttons.LEFT)) return false;
//        System.out.printf("touchDragged(%d,%d,%d))%n", screenX, screenY, pointer);
//        touchDown(screenX, screenY, pointer, lastButton);
        Arrays.stream(entities.toArray(Entity.class))
            .map(QDXBoardInput.MAPPER::get)
            .filter(Objects::nonNull)
            .peek(input -> input.add(FOCUS, new Vector2(screenX, screenY)))
            .forEach(input -> input.add(SELECT, new Vector2(screenX, screenY)));
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        Arrays.stream(entities.toArray(Entity.class))
            .map(QDXBoardInput.MAPPER::get)
            .filter(Objects::nonNull)
            .forEach(input -> input.add(FOCUS, new Vector2(screenX, screenY)));
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }
}
