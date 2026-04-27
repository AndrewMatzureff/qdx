package io.github.andrewmatzureff.qdx.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import io.github.andrewmatzureff.qdx.map.QDXTileMap;
import io.github.andrewmatzureff.qdx.map.QDXTileMapLayer;
import io.github.andrewmatzureff.qdx.map.QDXTileMapTile;
import lombok.Getter;

import java.util.Arrays;

import static com.badlogic.gdx.graphics.g2d.Batch.*;
import static com.badlogic.gdx.graphics.g2d.Batch.C2;
import static com.badlogic.gdx.graphics.g2d.Batch.C3;
import static com.badlogic.gdx.graphics.g2d.Batch.C4;
import static com.badlogic.gdx.graphics.g2d.Batch.U1;
import static com.badlogic.gdx.graphics.g2d.Batch.U2;
import static com.badlogic.gdx.graphics.g2d.Batch.U3;
import static com.badlogic.gdx.graphics.g2d.Batch.U4;
import static com.badlogic.gdx.graphics.g2d.Batch.V1;
import static com.badlogic.gdx.graphics.g2d.Batch.V2;
import static com.badlogic.gdx.graphics.g2d.Batch.V3;
import static com.badlogic.gdx.graphics.g2d.Batch.V4;
import static com.badlogic.gdx.graphics.g2d.Batch.X2;
import static com.badlogic.gdx.graphics.g2d.Batch.X3;
import static com.badlogic.gdx.graphics.g2d.Batch.X4;
import static com.badlogic.gdx.graphics.g2d.Batch.Y2;
import static com.badlogic.gdx.graphics.g2d.Batch.Y3;
import static com.badlogic.gdx.graphics.g2d.Batch.Y4;

public class QDXTileMapRenderer implements MapRenderer, Disposable {
    private static final int VB_INDEX_COUNT = 20;
    private final float unitScale;
    private final Batch batch;
    private final float[] vertices = new float[VB_INDEX_COUNT];
    private final Rectangle viewBounds = new Rectangle();

    @Getter
    private QDXTileMap currentMap;

    public QDXTileMapRenderer(QDXTileMap currentMap, float unitScale, Batch batch) {
        this.batch = batch;
        this.unitScale = unitScale;
        this.currentMap = currentMap;
    }

    @Override
    public void dispose() {
    }

    @Override
    public void render() {
//        currentMap.layers().forEach(this::renderLayer);
    }

    public void renderLayer(QDXTileMapLayer layer) {
        final Color batchColor = batch.getColor();
//        final float color = batchColor.toFloatBits();//getTileLayerColor(layer, batchColor);

        final int layerWidth = layer.width();
        final int layerHeight = layer.height();

        final float layerTileWidth = layer.tileWidth() * unitScale;
        final float layerTileHeight = layer.tileHeight() * unitScale;

        final float layerOffsetX = layer.renderOffsetX() * unitScale - viewBounds.x * (layer.parallaxX() - 1);
        // offset in tiled is y down, so we flip it
        final float layerOffsetY = -layer.renderOffsetY() * unitScale - viewBounds.y * (layer.parallaxY() - 1);

        final int col1 = Math.max(0, (int)((viewBounds.x - layerOffsetX) / layerTileWidth));
        final int col2 = Math.min(layerWidth,
            (int)((viewBounds.x + viewBounds.width + layerTileWidth - layerOffsetX) / layerTileWidth));

        final int row1 = Math.max(0, (int)((viewBounds.y - layerOffsetY) / layerTileHeight));
        final int row2 = Math.min(layerHeight,
            (int)((viewBounds.y + viewBounds.height + layerTileHeight - layerOffsetY) / layerTileHeight));

        float y = row2 * layerTileHeight + layerOffsetY;
        float xStart = col1 * layerTileWidth + layerOffsetX;
        final float[] vertices = this.vertices;

//        for (int row = row2; row >= row1; row--) {
        for (int row = row2 - 1; row >= row1; row--) {
            float x = xStart;
            for (int col = col1; col < col2; col++) {
                final QDXTileMapLayer.Cell cell = layer.getCell(col, row);
                if (cell == null) {
                    x += layerTileWidth;
                    continue;
                }
                final QDXTileMapTile tile = cell.tile();

                if (tile != null) {
                    final float color = batchColor.mul(tile.color()).toFloatBits();
                    final boolean flipX = cell.flipHorizontally();
                    final boolean flipY = cell.flipVertically();
                    final int rotations = cell.rotation();

                    TextureRegion region = tile.textureRegion();

                    float x1 = x + tile.getOffsetX() * unitScale;
                    float y1 = y + tile.getOffsetY() * unitScale;
                    float x2 = x1 + region.getRegionWidth() * unitScale;
                    float y2 = y1 + region.getRegionHeight() * unitScale;

                    float u1 = region.getU();
                    float v1 = region.getV2();
                    float u2 = region.getU2();
                    float v2 = region.getV();

                    vertices[X1] = x1;
                    vertices[Y1] = y1;
                    vertices[C1] = color;
                    vertices[U1] = u1;
                    vertices[V1] = v1;

                    vertices[X2] = x1;
                    vertices[Y2] = y2;
                    vertices[C2] = color;
                    vertices[U2] = u1;
                    vertices[V2] = v2;

                    vertices[X3] = x2;
                    vertices[Y3] = y2;
                    vertices[C3] = color;
                    vertices[U3] = u2;
                    vertices[V3] = v2;

                    vertices[X4] = x2;
                    vertices[Y4] = y1;
                    vertices[C4] = color;
                    vertices[U4] = u2;
                    vertices[V4] = v1;

                    if (flipX) {
                        float temp = vertices[U1];
                        vertices[U1] = vertices[U3];
                        vertices[U3] = temp;
                        temp = vertices[U2];
                        vertices[U2] = vertices[U4];
                        vertices[U4] = temp;
                    }
                    if (flipY) {
                        float temp = vertices[V1];
                        vertices[V1] = vertices[V3];
                        vertices[V3] = temp;
                        temp = vertices[V2];
                        vertices[V2] = vertices[V4];
                        vertices[V4] = temp;
                    }
                    if (rotations != 0) {
                        switch (rotations) {
                            case TiledMapTileLayer.Cell.ROTATE_90: {
                                float tempV = vertices[V1];
                                vertices[V1] = vertices[V2];
                                vertices[V2] = vertices[V3];
                                vertices[V3] = vertices[V4];
                                vertices[V4] = tempV;

                                float tempU = vertices[U1];
                                vertices[U1] = vertices[U2];
                                vertices[U2] = vertices[U3];
                                vertices[U3] = vertices[U4];
                                vertices[U4] = tempU;
                                break;
                            }
                            case TiledMapTileLayer.Cell.ROTATE_180: {
                                float tempU = vertices[U1];
                                vertices[U1] = vertices[U3];
                                vertices[U3] = tempU;
                                tempU = vertices[U2];
                                vertices[U2] = vertices[U4];
                                vertices[U4] = tempU;
                                float tempV = vertices[V1];
                                vertices[V1] = vertices[V3];
                                vertices[V3] = tempV;
                                tempV = vertices[V2];
                                vertices[V2] = vertices[V4];
                                vertices[V4] = tempV;
                                break;
                            }
                            case TiledMapTileLayer.Cell.ROTATE_270: {
                                float tempV = vertices[V1];
                                vertices[V1] = vertices[V4];
                                vertices[V4] = vertices[V3];
                                vertices[V3] = vertices[V2];
                                vertices[V2] = tempV;

                                float tempU = vertices[U1];
                                vertices[U1] = vertices[U4];
                                vertices[U4] = vertices[U3];
                                vertices[U3] = vertices[U2];
                                vertices[U2] = tempU;
                                break;
                            }
                        }
                    }
                    batch.draw(region.getTexture(), vertices, 0, VB_INDEX_COUNT);
                }
                x += layerTileWidth;
            }
            y -= layerTileHeight;
        }
    }

    @Override
    public void render(int[] layers) {
//        Arrays
//            .stream(layers)
//            .mapToObj(i -> currentMap.layers().get(i))
//            .forEach(this::renderLayer);
    }

    public void setMap(QDXTileMap map) {
        this.currentMap = map;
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

    @Override
    public void setView(Matrix4 projectionMatrix, float viewBoundsX, float viewBoundsY, float viewBoundsWidth, float viewBoundsHeight) {
        batch.setProjectionMatrix(projectionMatrix);
        viewBounds.set(viewBoundsX, viewBoundsY, viewBoundsWidth, viewBoundsHeight);
    }
}
