package io.github.andrewmatzureff.qdx.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import lombok.Getter;

@Getter
public class QDXTile implements Component {
    public static final ComponentMapper<QDXTile> MAPPER = ComponentMapper.getFor(QDXTile.class);

    private final TextureRegion textureRegion;
    private final Color color;

    public QDXTile(TextureRegion textureRegion, Color color) {
        this.textureRegion = textureRegion;
        this.color = color;
    }
}
