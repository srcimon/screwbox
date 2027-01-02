package dev.screwbox.playground.game.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.core.StaticBoundsComponent;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.navigation.AvoidanceComponent;
import dev.screwbox.core.environment.navigation.ObstacleComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.playground.game.content.landscape.pits.PitComponent;
import dev.screwbox.tiled.Tile;

public class Pit implements Blueprint<Tile> {

    @Override
    public Entity assembleFrom(Tile tile) {
        return new Entity()
            .bounds(tile.bounds())
            .add(new StaticBoundsComponent())
            .add(new ObstacleComponent())
            .add(new PitComponent())
            .add(new RenderComponent(tile.sprite()));
    }
}
