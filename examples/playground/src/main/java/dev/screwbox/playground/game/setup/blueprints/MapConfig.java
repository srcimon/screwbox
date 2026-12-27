package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.navigation.NavigationRegionComponent;
import dev.screwbox.core.environment.rendering.CameraBoundsComponent;
import dev.screwbox.playground.game.teams.respawn.RespawnConfigComponent;
import dev.screwbox.tiled.Map;

public class MapConfig implements Blueprint<Map> {

    @Override
    public Entity assembleFrom(Map map) {
        return new Entity()
            .bounds(map.bounds())
            .add(new RespawnConfigComponent())
            .add(new CameraBoundsComponent())
            .add(new NavigationRegionComponent());
    }
}
