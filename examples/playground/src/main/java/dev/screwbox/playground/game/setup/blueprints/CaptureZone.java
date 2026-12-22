package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.playground.game.teams.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.tiled.GameObject;

public class CaptureZone implements AdvancedBlueprint<GameObject> {
    //TODO add names to all game objects
    //TODO add Static PropertiesReader interface: XY.teamName(Properties)
    @Override
    public Entity assembleFrom(GameObject source, IdPool idPool) {
        return new Entity(source.id())
            .name("capture zone (%s)".formatted(source.properties().getString("team-name")))
            .bounds(Bounds.atPosition(source.position(), 32, 32))
            .add(new CaptureZoneComponent(), zone -> zone.teamId = source.properties().getInt("team-id"));
    }
}
