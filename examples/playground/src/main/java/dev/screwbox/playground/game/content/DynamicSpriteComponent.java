package dev.screwbox.playground.game.content;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Component;
import dev.screwbox.tiled.Tileset;

public class DynamicSpriteComponent implements Component {

    public Vector velocity;
    public Tileset tileset;
}
