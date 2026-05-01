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
import io.github.andrewmatzureff.qdx.component.QDXTransform;
import io.github.andrewmatzureff.qdx.system.BoardLogicSystem;
import io.github.andrewmatzureff.qdx.system.BoardRenderSystem;

import java.util.Arrays;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen extends ScreenAdapter {
    private static final int[][] testMap = {
        {}
    };

    private final Engine engine;
    private final GDXGame game;
    private final BoardRenderSystem boardRenderSystem;
    private final BoardLogicSystem boardLogicSystem;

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

        boardLogicSystem = new BoardLogicSystem(
            game.getViewport(),
            game.getCamera()
        );

        engine.addSystem(boardLogicSystem);
        engine.addSystem(boardRenderSystem);

        final Entity board = engine.createEntity()
            .add(new QDXTransform(Vector2.Zero.cpy(), 0, Vector2.One.cpy(), Vector2.One.cpy(), 0))
            .add(new QDXBoard(game.getViewport(), game.getCamera(), QDXBoard.from(rawCells), new Texture("tile.png")))
        ;

        engine.addEntity(board);

    }

    @Override
    public void show() {
////        game.setInputProcessors(keyboardController);
////        keyboardController.setActiveState(GameControllerState.class);
//
////        tiledService.setMapChangeConsumer(engine.getSystem(RenderSystem.class)::setMap);
////        tiledService.setLoadObjectConsumer(tiledAshleyConfigurator::onLoadObject);
//
//        final TextureRegion textureRegion = new TextureRegion(new Texture("tile.png"));
////        final int r = 0xff0000ff, g = 0x00ff00ff, b = 0x0000ffff, y=r|g, c=g|b, m=b|r;
//        final int ff1=255-255/6,ff2=255-ff1*2,ff3=255-ff1*3,ff4=255-ff1*4,ff5=255-ff1*5,ff6=255-ff1*6;
////        final int r = 24, g = 16, b = 8, y=r|g, c=g|b, m=b|r;
//
//        final int[][] rawCells = {
////            {g,b,b,b,b,r},
////            {g,g,b,b,r,r},
////            {g,g,g,r,r,r},
////            {g,g,y,r,r,r},
////            {m,y,y,y,r,r},
////            {m,c,c,c,r,r},
//
//            {ff1<<24|255,ff2<<24|255,ff3<<24|255,ff4<<24|255,ff5<<24|255,ff6<<24|255,},
//            {ff1<<16|255,ff2<<16|255,ff3<<16|255,ff4<<16|255,ff5<<16|255,ff6<<16|255,},
//            {ff1<< 8|255,ff2<< 8|255,ff3<< 8|255,ff4<< 8|255,ff5<< 8|255,ff6<< 8|255,},
//            {ff1<<24|ff1<<16|255,ff2<<24|ff2<<16|255,ff3<<24|ff3<<16|255,ff4<<24|ff4<<16|255,ff5<<24|ff5<<16|255,ff6<<24|ff6<<16|255,},
//            {ff1<<16|ff1<< 8|255,ff2<<16|ff2<< 8|255,ff3<<16|ff3<< 8|255,ff4<<16|ff4<< 8|255,ff5<<16|ff5<< 8|255,ff6<<16|ff6<< 8|255,},
//            {ff1<< 8|ff1<<24|255,ff2<< 8|ff2<<24|255,ff3<< 8|ff3<<24|255,ff4<< 8|ff4<<24|255,ff5<< 8|ff5<<24|255,ff6<< 8|ff6<<24|255,},
//        };
//
//        final QDXTileMapLayer.Cell[][] cells = Arrays
//            .stream(rawCells)
//            .map(Arrays::stream)
//            .map(row -> row.mapToObj(color -> new QDXTileMapLayer.Cell(
//                new QDXTileMapTile(textureRegion, 0, 0, new Color(color)), false, false, 0)))
//            .map(row -> row.toArray(QDXTileMapLayer.Cell[]::new))
//            .toArray(QDXTileMapLayer.Cell[][]::new);
//
//        final QDXTileMap map = new QDXTileMap(List.of(new QDXTileMapLayer(
//            cells,
//            null,
//            rawCells.length, rawCells.length,
//            1, 1,
//            0, 0,
//            0, 0)));//tiledService.loadMap(MapAsset.MAIN);
//
////        renderSystem.setMap(map);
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            System.out.println("W");
        }
    }

    @Override
    public void dispose() {
        Arrays.stream(engine.getSystems().toArray())
            .filter(Disposable.class::isInstance)
            .map(Disposable.class::cast)
            .forEach(Disposable::dispose);
    }
}
