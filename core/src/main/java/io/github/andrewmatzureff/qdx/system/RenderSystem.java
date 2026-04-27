package io.github.andrewmatzureff.qdx.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.andrewmatzureff.qdx.component.QDXTransform;
import io.github.andrewmatzureff.qdx.component.QDXTile;
import io.github.andrewmatzureff.qdx.map.QDXTileMap;
import io.github.andrewmatzureff.qdx.render.QDXTileMapRenderer;

import static io.github.andrewmatzureff.qdx.GDXGame.UNIT_SCALE;

public class RenderSystem extends IteratingSystem implements Disposable {
    private final QDXTileMapRenderer mapRenderer;
    private final Batch batch;
    private final Viewport viewport;
    private final OrthographicCamera camera;

    public RenderSystem(Batch batch, Viewport viewport, OrthographicCamera camera) {
        super(Family.all(QDXTile.class, QDXTransform.class).get());
        this.viewport = viewport;
        this.batch = batch;
        this.camera = camera;
        this.mapRenderer = new QDXTileMapRenderer(null, UNIT_SCALE, batch);
    }

    public void setMap(QDXTileMap map) {
        mapRenderer.setMap(map);
    }

    @Override
    public void update(float delta) {
        viewport.apply();

        batch.begin();
        batch.setColor(Color.WHITE);
        mapRenderer.setView(camera);
        mapRenderer.getCurrentMap().layers().forEach(mapRenderer::renderLayer);
//        forceSort();
        super.update(delta);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    @Override
    public void dispose() {
        mapRenderer.dispose();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        QDXTransform transform = QDXTransform.MAPPER.get(entity);
        QDXTile graphic = QDXTile.MAPPER.get(entity);

        if (graphic.getTextureRegion() == null) {
            return;
        }

        Vector2 position = transform.position();
        Vector2 scale = transform.scale();
        Vector2 size = transform.size();

        batch.setColor(graphic.getColor());
//        batch.draw(graphic.getTextureRegion()
//            , position.x - size.x * (1f - scale.x) * 0.5f
//            , position.y - size.y * (1f - scale.y) * 0.5f
//            , size.x * 0.5f
//            , size.y * 0.5f
//            , size.x
//            , size.y
//            , scale.x
//            , scale.y
//            , transform.rotationDeg());
    }
}
