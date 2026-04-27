package io.github.andrewmatzureff.qdx.map;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.List;

public record QDXTileMap(List<QDXTileMapLayer> layers) {
}
