package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.andrewmatzureff.qdx.util.Tuple;
import lombok.*;

import java.util.Arrays;
import java.util.Comparator;

import static io.github.andrewmatzureff.qdx.GDXGame.UNIT_SCALE;

@Getter
public class QDXBoard implements Component {
    public static final ComponentMapper<QDXBoard> MAPPER = ComponentMapper.getFor(QDXBoard.class);

    private final Viewport viewport;
    private final OrthographicCamera camera;
    private final int width, height;
    private final float worldWidth, worldHeight;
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

        height = tiles.length;
        width = Arrays.stream(tiles)
            .map(row -> row.length)
            .min(Comparator.naturalOrder())
            .orElse(0);
        worldWidth = width * UNIT_SCALE * Tile.SIZE;
        worldHeight = height * UNIT_SCALE * Tile.SIZE;
    }

    private Tile get(final int x, int y, final boolean flipY) {
        y = flipY ? tiles.length - 1 - y : y;
        if (!this.contains(x, y))
            throw new IllegalArgumentException(
                "Tried to get Tile at '%s' which is out of bounds!"
                    .formatted(Tuple.of(x, y))
            );
        return tiles[y][x];
    }

    public Tile get(Tuple.Int2 coordinate) {
        return get(coordinate.x(), coordinate.y(), false);
    }

    public Tile getYFlipped(Tuple.Int2 coordinate) {
        return get(coordinate.x(), coordinate.y(), true);
    }

    public boolean contains(Tuple.Int2 coordinate) {return contains(coordinate.x(), coordinate.y());}

    public boolean containsYFlipped(Tuple.Int2 coordinate) {
        return contains(coordinate.x(), tiles.length - 1 - coordinate.y());
    }

    private boolean contains(final int x, final int y) {
        return x >= 0
            && y >= 0
            && y < tiles.length
            && x < tiles[y].length;
    }

    public static Tile[][] from(int[][] tiles) {
//        return Arrays.stream(tiles)
//            .map(Arrays::stream)
//            .map(row -> row.mapToObj(Color::new))
//            .map(row -> row.map(Tile::new))
//            .map(row -> row.toArray(Tile[]::new))
//            .toArray(Tile[][]::new);
        final int[] x = {0}, y = {0};
        return Arrays.stream(tiles)
            .map(Arrays::stream)
            .map(row -> row.mapToObj(Color::new))
            .map(row -> row.map(color -> Tile.of(color, x[0]++, y[0])))
            .map(row -> row.toArray(Tile[]::new))
            .peek(_ -> {x[0] = 0; y[0]++;})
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
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class Tile {
        public static float SIZE = 16;
        final @EqualsAndHashCode.Include Color color;
        final @EqualsAndHashCode.Include Tuple.Int2 cell;
        boolean hovered; Mark mark = Mark.FREE;
        public boolean isMarked(Tile.Mark mark) {return mark.isPresent(this);}
//        public boolean isHovered() {return hovered > 0;}
//        public void setHovered(boolean hovered) {
//            this.hovered = Math.max(0, this.hovered + (hovered ? 1 : -1));
//        }
        public void hover() {setHovered(true);}
        public void unhover() {setHovered(false);}
        private static Tile of(Color color, int x, int y) {return new Tile(color, new Tuple.Int2(x, y));}
        public enum Mark {
            FREE, X, QUEEN;
            public boolean isPresent(Tile tile) {return tile.getMark() == this;}
            public void apply(Tile tile) {tile.setMark(this);}
            public Mark next() {return values()[(ordinal() + 1) % values().length];}
        }
    }
}
