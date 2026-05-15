package io.github.andrewmatzureff.qdx.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.andrewmatzureff.qdx.component.QDXBoard;
import io.github.andrewmatzureff.qdx.component.QDXBoardInput;
import io.github.andrewmatzureff.qdx.component.QDXBoardMarker;
import io.github.andrewmatzureff.qdx.input.Command;
import io.github.andrewmatzureff.qdx.util.Tuple;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;

public class BoardMarkerSystem extends IteratingSystem {
    private final Viewport viewport;

    public BoardMarkerSystem(Viewport viewport) {
        super(Family.all(QDXBoard.class, QDXBoardMarker.class, QDXBoardInput.class).get());
        this.viewport = viewport;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        final var input = QDXBoardInput.MAPPER.get(entity);
        final var marker = QDXBoardMarker.MAPPER.get(entity);
        final var board = QDXBoard.MAPPER.get(entity);
        final float halfBoardWorldWidth = board.getWorldWidth() / 2;
        final float halfBoardWorldHeight = board.getWorldHeight() / 2;

        Arrays.stream(board.getTiles())
            .map(Arrays::stream)
            .forEach(row -> row.forEach(QDXBoard.Tile::unhover));

        if (input.peek().isEmpty())
            input.add(Command.FOCUS, new Vector2(Gdx.input.getX(), Gdx.input.getY()));

        input.flush();
        for (Optional<Command> next = input.peek(); next.isPresent(); next = input.peek()) {
            switch (next.get()) {
                case INIT_SELECTION -> Optional.of(Vector2.class)
                    .map(input::next)
                    .map(viewport::unproject)
                    .map(v -> v.add(halfBoardWorldWidth, halfBoardWorldHeight))
                    .map(Tuple::<Tuple.Int2>of)
                    .filter(board::containsYFlipped)
                    .map(board::getYFlipped)
                    .ifPresent(marker::initSelection);

                case SELECT -> Optional.of(Vector2.class)
                    .map(input::next)
                    .map(viewport::unproject)
                    .map(v -> v.add(halfBoardWorldWidth, halfBoardWorldHeight))
                    .map(Tuple::<Tuple.Int2>of)
                    .filter(board::containsYFlipped)
                    .map(board::getYFlipped)
                    .ifPresent(marker::select);

                case FOCUS -> Optional.of(Vector2.class)
                    .map(input::next)
                    .map(viewport::unproject)
                    .map(v -> v.add(halfBoardWorldWidth, halfBoardWorldHeight))
                    .map(Tuple::<Tuple.Int2>of)
                    .filter(board::containsYFlipped)
                    .map(board::getYFlipped)
                    .ifPresent(QDXBoard.Tile::hover);

                case COMMIT -> processSelection(marker, input.next() == Command.COMMIT);
                case CANCEL -> {}//data = input.next(Vector2.class);
            }
        }

        processSelection(marker, false);
    }

    private void processSelection(QDXBoardMarker marker, final boolean commit) {
        final var src = marker.getInitialSelectionMark();
        switch (src) {
            case FREE -> marker.getSelection()
                .stream()
                .peek(QDXBoard.Tile::hover)
                .filter(QDXBoard.Tile.Mark.FREE::isPresent)
                .forEach(QDXBoard.Tile.Mark.X::apply);

            case X, QUEEN -> Stream.of(marker.getInitialSelection())
                .peek(QDXBoard.Tile::hover)
                .filter(_ -> commit && !swap(marker))
                .findFirst()
                .ifPresent(src.next()::apply);

            case null -> {return;}
        }

        if (commit) {
            marker.commit();
        }
    }

    private boolean swap(QDXBoardMarker marker) {
        final var temp = marker.getInitialSelectionMark();
        marker.getInitialSelection().setMark(marker.getFinalSelectionMark());
        marker.getFinalSelection().setMark(temp);
        return marker.getInitialSelection() != marker.getFinalSelection();
    }
}
