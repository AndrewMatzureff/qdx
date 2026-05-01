package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.Viewport;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Getter
public class QDXBoard implements Component {
    public static final ComponentMapper<QDXBoard> MAPPER = ComponentMapper.getFor(QDXBoard.class);

    private final Viewport viewport;
    private final OrthographicCamera camera;
    private final Tile[][] tiles;
    private final Tile[][] transpose;
    private final Texture texture;
    private final Rectangle viewBounds = new Rectangle();

    public QDXBoard(Viewport viewport, OrthographicCamera camera, Tile[][] tiles, Texture texture) {
        this.viewport = viewport;
        this.camera = camera;
        this.tiles = tiles;
        this.transpose = transpose(tiles);
        this.texture = texture;
    }

    public static Tile[][] from(int[][] tiles) {
        return Arrays.stream(tiles)
            .map(Arrays::stream)
            .map(row -> row.mapToObj(Color::new))
            .map(row -> row.map(Tile::new))
            .map(row -> row.toArray(Tile[]::new))
            .toArray(Tile[][]::new);
    }

    static Tile[][] transpose(Tile[][] tiles) {
        final Tile[][] transpose = Arrays.stream(tiles)
            .map(row -> Arrays.copyOf(row, row.length))
            .toArray(Tile[][]::new);

        for (int r = 0; r < transpose.length; r++) {
            for (int c = r; c < transpose.length; c++) {
                transpose[c][r] = transpose[r][c];
            }
        }

        return transpose;
    }

    public record Cell(int row, int column) {}

    @Getter
    @Setter
    @RequiredArgsConstructor
    public static class Tile {
        public static float SIZE = 16;
        final Color color; boolean hovered; Mark mark = Mark.FREE;
        public enum Mark {FREE, X, QUEEN}
    }
}
