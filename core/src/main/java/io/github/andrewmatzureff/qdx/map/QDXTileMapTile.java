package io.github.andrewmatzureff.qdx.map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public record QDXTileMapTile(TextureRegion textureRegion,
                             float getOffsetX,
                             float getOffsetY,
                             Color color) {}
