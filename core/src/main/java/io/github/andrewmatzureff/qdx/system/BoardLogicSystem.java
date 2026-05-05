package io.github.andrewmatzureff.qdx.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.andrewmatzureff.qdx.component.QDXBoard;
import io.github.andrewmatzureff.qdx.component.QDXTransform;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static io.github.andrewmatzureff.qdx.GDXGame.UNIT_SCALE;

public class BoardLogicSystem extends IteratingSystem implements Disposable {
    private final Viewport viewport;

    private int lastMark = 0;
    private boolean wasTouched = false;

    public BoardLogicSystem(Viewport viewport, OrthographicCamera camera) {
        super(Family.all(QDXBoard.class, QDXTransform.class).get());
        this.viewport = viewport;
        //        this.mapRenderer = new QDXTileMapRenderer(null, UNIT_SCALE, batch);
    }

//    public void setMap(QDXTileMap map) {
//        mapRenderer.setMap(map);
//    }

    @Override
    public void update(float delta) {
        viewport.apply();
        super.update(delta);
    }

    private Vector2 getWorldMouse() {
        final Vector3 worldCoordinates = new Vector3();

        worldCoordinates.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(worldCoordinates);
        return new Vector2(worldCoordinates.x, worldCoordinates.y);
    }

    @Override
    public void dispose() {
        //mapRenderer.dispose();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        final QDXTransform transform = QDXTransform.MAPPER.get(entity);
        final QDXBoard board = QDXBoard.MAPPER.get(entity);

        flagHovered(board, transform);
        applyMark(board, transform);
    }

    private void flagHovered(QDXBoard board, QDXTransform transform) {
        final float size = QDXBoard.Tile.SIZE;
        final float w = UNIT_SCALE * size;
        final float h = UNIT_SCALE * size;
        final Vector2 mouse = getWorldMouse();
        final Rectangle bounds = new Rectangle();
        final QDXBoard.Tile[][] tiles = board.getTiles();

        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                final float x = c * w;
                final float y = r * h;

                bounds.set(x + UNIT_SCALE, y + UNIT_SCALE, w - 2 * UNIT_SCALE, h - 2 * UNIT_SCALE);
                tiles[tiles.length - 1 - r][c].setHovered(bounds.contains(mouse));
            }
        }
    }

    private void applyMark(QDXBoard board, QDXTransform transform) {
        final QDXBoard.Tile[][] tiles = board.getTiles();

        final List<QDXBoard.Tile> hovered = Arrays.stream(tiles)
            .flatMap(Arrays::stream)
            .filter(QDXBoard.Tile::isHovered)
            .toList();

        if (hovered.size() > 1) {
            throw new RuntimeException("Expected exactly 1 tile to be hovered but found %d!".formatted(hovered.size()));
        }

        final boolean isTouched = Gdx.input.isTouched();

        hovered.forEach(tile -> {
            if (wasTouched && !isTouched) {
                final var marks = QDXBoard.Tile.Mark.values();

                tile.setMark(marks[(tile.getMark().ordinal() + 1) % marks.length]);
            }
        });

        wasTouched = isTouched;
    }
}
