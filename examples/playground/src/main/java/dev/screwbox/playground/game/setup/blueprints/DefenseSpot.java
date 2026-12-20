package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.playground.game.teams.bots.DefenseSpotComponent;
import dev.screwbox.tiled.GameObject;

public class DefenseSpot implements AdvancedBlueprint<GameObject> {

    @Override
    public Entity assembleFrom(GameObject source, IdPool idPool) {
        return new Entity(idPool.allocateId())
            .bounds(source.bounds())
            .add(new DefenseSpotComponent(), config -> config.teamId = source.properties().getInt("team-id"));
    }
}
