package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.tiled.Tile;

public class WallTopEdge implements Blueprint<Tile> {

    @Override
    public Entity assembleFrom(Tile tile) {
        return new Entity()
            .bounds(tile.bounds())
            .add(new RenderComponent(tile.sprite(), 10 + tile.layer().order()));
    }
}
