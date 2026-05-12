package io.github.andrewmatzureff.qdx.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.andrewmatzureff.qdx.component.QDXBoard;
import io.github.andrewmatzureff.qdx.component.QDXTransform;
import io.github.andrewmatzureff.qdx.util.Tuple;

import java.util.Arrays;
import java.util.Comparator;

import static io.github.andrewmatzureff.qdx.GDXGame.UNIT_SCALE;

public class BoardRenderSystem extends IteratingSystem implements Disposable {
//    private final QDXTileMapRenderer mapRenderer;
    private final Batch batch;
    private final ShapeRenderer shapeRenderer;
    private final Viewport viewport;
    private final OrthographicCamera camera;
    private final Rectangle viewBounds = new Rectangle();

    public BoardRenderSystem(Batch batch, ShapeRenderer shapeRenderer, Viewport viewport, OrthographicCamera camera) {
        super(Family.all(QDXBoard.class, QDXTransform.class).get());
        this.shapeRenderer = shapeRenderer;
        this.viewport = viewport;
        this.batch = batch;
        this.camera = camera;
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

    public void setView (OrthographicCamera camera) {
        final float width = camera.viewportWidth * camera.zoom;
        final float height = camera.viewportHeight * camera.zoom;
        final float w = width * Math.abs(camera.up.y) + height * Math.abs(camera.up.x);
        final float h = height * Math.abs(camera.up.y) + width * Math.abs(camera.up.x);

        setView(camera.combined,
            camera.position.x - w / 2,
            camera.position.y - h / 2,
            w, h);
    }

//    @Override
    public void setView(Matrix4 projectionMatrix, float viewBoundsX, float viewBoundsY, float viewBoundsWidth, float viewBoundsHeight) {
        batch.setProjectionMatrix(projectionMatrix);
        shapeRenderer.setProjectionMatrix(projectionMatrix);
        viewBounds.set(viewBoundsX, viewBoundsY, viewBoundsWidth, viewBoundsHeight);
    }

    @Override
    public void dispose() {
        //mapRenderer.dispose();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        QDXTransform transform = QDXTransform.MAPPER.get(entity);
        QDXBoard board = QDXBoard.MAPPER.get(entity);

        batch.begin();
        batch.setColor(Color.WHITE);
//        mapRenderer.setView(camera);
        setView(camera);
//        mapRenderer.getCurrentMap().layers().forEach(mapRenderer::renderLayer);
        final float size = QDXBoard.Tile.SIZE;
        final QDXBoard.Tile[][] tiles = board.getTiles();
        final float width = tiles[0].length * UNIT_SCALE * size;
        final float height = tiles.length * UNIT_SCALE * size;
        final float w = UNIT_SCALE * size;
        final float h = UNIT_SCALE * size;
        final Vector2 mouse = getWorldMouse();
        final Rectangle tileBounds = new Rectangle();
        final Color tempColor = new Color();

        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                final float x = c * w;
                final float y = r * h;
                final QDXBoard.Tile tile = tiles[tiles.length - 1 - r][c];

                tileBounds.set(x + UNIT_SCALE, y + UNIT_SCALE, w - 2 * UNIT_SCALE, h - 2 * UNIT_SCALE);
                tempColor.set(tile.getColor());

                final float lerp = tile.isHovered() ? 0.25f : 0f;

                batch.setColor(tempColor.lerp(Color.BLACK, lerp));
//                final float x = c * w + w / 2;
//                final float y = r * h + h / 2;
//                batch.draw(texture, x + viewBounds.width / 2 - width / 2, y + viewBounds.height / 2 - height / 2, w, h);
                batch.draw(board.getTexture(), x, y, w, h);
//                tile.setHovered(false);
            }
        }

//        forceSort();
        batch.setColor(Color.WHITE);
        batch.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.GRAY);

        for (int i = 1; i <= tiles.length; i++) {
            final float y = i * h;
            final float x1 = 0;
            final float x2 = tiles[i - 1].length * h;
            shapeRenderer.line(x1, y, x2, y);
        }

        final int columns = Arrays.stream(tiles).map(row -> row.length).max(Comparator.naturalOrder()).orElse(0);

        for (int r = 1; r <= columns; r++) {
            final float x = r * w;
            final float y1 = 0;
            final float y2 = tiles[r - 1].length * w;
            shapeRenderer.line(x, y1, x, y2);
        }

        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                final float x = c * w;
                final float y = r * h;
                final QDXBoard.Tile tile = tiles[tiles.length - 1 - r][c];

                tempColor.set(1f, 1f, 1f, 2f).sub(tile.getColor()).clamp();
                shapeRenderer.setColor(tempColor);

                switch (tile.getMark()) {
                    case X -> {
                        shapeRenderer.line(x + 0.25f * w, y + 0.25f * h, x + 0.75f * w, y + 0.75f * h);
                        shapeRenderer.line(x + 0.25f * w, y + 0.75f * h, x + 0.75f * w, y + 0.25f * h);
                    }

                    case QUEEN -> {
//                        shapeRenderer.circle(x + 0.5f * w, y + 0.5f * h, Math.min(w, h) * 0.5f);
                        shapeRenderer.circle(x + 0.5f * w, y + 0.5f * h, Math.min(w, h) * 0.4f);
                        shapeRenderer.circle(x + 0.5f * w, y + 0.5f * h, Math.min(w, h) * 0.3f);
                        shapeRenderer.circle(x + 0.5f * w, y + 0.5f * h, Math.min(w, h) * 0.2f);
//                        shapeRenderer.circle(x + 0.5f * w, y + 0.5f * h, Math.min(w, h) * 0.1f);
                    }

                    default -> {}
                }
            }
        }

        shapeRenderer.end();
    }
}
