package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

@Getter
public class QDXBoardMarker implements Component {
    public static final ComponentMapper<QDXBoardMarker> MAPPER = ComponentMapper.getFor(QDXBoardMarker.class);

    private final Set<QDXBoard.Tile> selection = new HashSet<>();

    private QDXBoard.Tile initialSelection;
    private QDXBoard.Tile finalSelection;
    private QDXBoard.Tile.Mark initialSelectionMark;
    private QDXBoard.Tile.Mark finalSelectionMark;
    private boolean selecting = false;

    public void commit() {
        selecting = false;
        initialSelection = null;
        finalSelection = null;
        initialSelectionMark = null;
        finalSelectionMark = null;
        selection.clear();
    }

    public void initSelection(QDXBoard.Tile tile) {
        selecting = true;
        initialSelection = tile;
        finalSelection = tile;
        initialSelectionMark = tile.getMark();
        finalSelectionMark = tile.getMark();
    }

    public void select(QDXBoard.Tile tile) {
        if (isSelecting()) {
            selection.add(finalSelection = tile);
            finalSelectionMark = finalSelection.getMark();
        }
    }
}
