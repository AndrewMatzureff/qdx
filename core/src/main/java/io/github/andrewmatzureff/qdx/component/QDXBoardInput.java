package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class QDXBoardInput implements Component {
    public static ComponentMapper<QDXBoardInput> MAPPER = ComponentMapper.getFor(QDXBoardInput.class);

//    private QDXBoard.Cell focus = null;
//    private QDXBoard.Cell initial = null;
//    private Set<QDXBoard.Cell> selection = null;
    private Vector2 mouseCurrentPosition = new Vector2();
    private Vector2 mousePressedPosition = new Vector2();
    private Vector2 mouseReleasedPosition = new Vector2();
    private List<Vector2> mouseDraggedPositions = new ArrayList<>(); // TODO: use a vector pool
}
