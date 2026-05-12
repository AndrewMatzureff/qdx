package io.github.andrewmatzureff.qdx;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import io.github.andrewmatzureff.qdx.component.QDXBoard;
import io.github.andrewmatzureff.qdx.component.QDXBoardInput;
import io.github.andrewmatzureff.qdx.component.QDXBoardMarker;
import io.github.andrewmatzureff.qdx.component.QDXTransform;
import io.github.andrewmatzureff.qdx.input.QDXBoardInputMapper;
import io.github.andrewmatzureff.qdx.system.BoardMarkerSystem;
import io.github.andrewmatzureff.qdx.system.BoardRenderSystem;

import java.util.Arrays;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen extends ScreenAdapter {
    private static final int[][] testMap = {
        {}
    };

    private final Engine engine;
    private final GDXGame game;
    private final QDXBoardInputMapper boardInputMapper;
    private final BoardRenderSystem boardRenderSystem;
    private final BoardMarkerSystem boardMarkerSystem;

    public GameScreen(GDXGame game) {
        this.game = game;
        engine = new Engine();

        final TextureRegion textureRegion = new TextureRegion(new Texture("tile.png"));
        final int r = 0xff0000ff, g = 0x00ff00ff, b = 0x0000ffff, y=r|g, c=g|b, m=b|r;

        final int[][] rawCells = {
            {g,b,b,b,b,r},
            {g,g,b,b,r,r},
            {g,g,g,r,r,r},
            {g,g,y,r,r,r},
            {m,y,y,y,r,r},
            {m,c,c,c,r,r},
        };

        boardRenderSystem = new BoardRenderSystem(
            game.getBatch(),
            game.getShapeRenderer(),
            game.getViewport(),
            game.getCamera()
        );

        boardMarkerSystem = new BoardMarkerSystem(
            game.getViewport()
        );

        boardInputMapper = new QDXBoardInputMapper(engine);

//        engine.addSystem(boardLogicSystem);
        engine.addSystem(boardMarkerSystem);
        engine.addSystem(boardRenderSystem);

        final Entity board = engine.createEntity()
            .add(new QDXTransform(Vector2.Zero.cpy(), 0, Vector2.One.cpy(), Vector2.One.cpy(), 0))
            .add(new QDXBoard(game.getViewport(), game.getCamera(), QDXBoard.from(rawCells), new Texture("tile.png")))
            .add(new QDXBoardInput())
            .add(new QDXBoardMarker())
        ;

        engine.addEntity(board);

    }

    @Override
    public void show() {
        game.setInputProcessors(boardInputMapper);
    }

    @Override
    public void hide() {
        engine.removeAllEntities();
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1f / 30);
        game.getCamera().zoom = 1;//(float) Math.sin(System.nanoTime() / 1000000000d)+1f;
        engine.update(delta);
    }

    @Override
    public void dispose() {
        Arrays.stream(engine.getSystems().toArray())
            .filter(Disposable.class::isInstance)
            .map(Disposable.class::cast)
            .forEach(Disposable::dispose);
    }
}
