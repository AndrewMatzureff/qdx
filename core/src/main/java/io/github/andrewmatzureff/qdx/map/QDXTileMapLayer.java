package io.github.andrewmatzureff.qdx.map;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public record QDXTileMapLayer(Cell[][] cells,
                              TextureRegion tileFace,
                              int width,
                              int height,
                              int tileWidth,
                              int tileHeight,
                              int renderOffsetX,
                              int renderOffsetY,
                              int parallaxX,
                              int parallaxY) {
    public record Cell(QDXTileMapTile tile, boolean flipHorizontally, boolean flipVertically, int rotation) {}
    public Cell getCell(int column, int row) {return cells[row][column];}
}
