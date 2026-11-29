package dev.screwbox.playground.game.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.playground.game.teams.DefensePositionComponent;
import dev.screwbox.tiled.GameObject;

public class DefencePosition implements AdvancedBlueprint<GameObject> {

    @Override
    public Entity assembleFrom(GameObject source, IdPool idPool) {
        return new Entity(idPool.allocateId())
            .bounds(source.bounds())
            .add(new DefensePositionComponent(), config -> config.teamId = source.properties().getInt("team-id"));
    }
}
