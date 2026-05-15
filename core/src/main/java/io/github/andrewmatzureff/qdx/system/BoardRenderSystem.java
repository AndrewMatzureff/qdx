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

    public BoardRenderSystem(Batch batch, ShapeRenderer shapeRenderer, Viewport viewport, OrthographicCamera camera) {
        super(Family.all(QDXBoard.class, QDXTransform.class).get());
        this.shapeRenderer = shapeRenderer;
        this.viewport = viewport;
        this.batch = batch;
        this.camera = camera;
    }

    @Override
    public void update(float delta) {
        viewport.apply();
        super.update(delta);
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
//        viewBounds.set(viewBoundsX, viewBoundsY, viewBoundsWidth, viewBoundsHeight);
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
        final float w = UNIT_SCALE * size;
        final float h = UNIT_SCALE * size;
        final float width = board.getWidth() * w;
        final float height = board.getHeight() * h;
        final float halfBoardWidth = width / 2;
        final float halfBoardHeight = height / 2;
        final Color tempColor = new Color();

        for (int r = 0; r < board.getHeight(); r++) {
            for (int c = 0; c < board.getWidth(); c++) {
                final float x = c * w;
                final float y = r * h;
                final QDXBoard.Tile tile = tiles[board.getHeight() - 1 - r][c];
                final float lerp = tile.isHovered() ? 0.25f : 0f;

                tempColor.set(tile.getColor());
                batch.setColor(tempColor.lerp(Color.BLACK, lerp));
                batch.draw(board.getTexture(), x - halfBoardWidth, y - halfBoardHeight, w, h);
            }
        }

//        forceSort();
        batch.setColor(Color.WHITE);
        batch.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.GRAY);

        for (int i = 1; i <= board.getHeight(); i++) {
            final float y = i * h - halfBoardHeight;
            final float x1 = 0 - halfBoardWidth;
            final float x2 = tiles[i - 1].length * h - halfBoardWidth;
            shapeRenderer.line(x1, y, x2, y);
        }

        for (int r = 1; r <= board.getHeight(); r++) {
            final float x = r * w - halfBoardWidth;
            final float y1 = 0 - halfBoardHeight;
            final float y2 = tiles[r - 1].length * w - halfBoardHeight;
            shapeRenderer.line(x, y1, x, y2);
        }

        for (int r = 0; r < board.getHeight(); r++) {
            for (int c = 0; c < board.getWidth(); c++) {
                final float x = c * w - halfBoardWidth;
                final float y = r * h - halfBoardHeight;
                final QDXBoard.Tile tile = tiles[board.getHeight() - 1 - r][c];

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
