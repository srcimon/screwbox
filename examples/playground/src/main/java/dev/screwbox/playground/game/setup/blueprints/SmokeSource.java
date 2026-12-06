package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.smoke.SmokeEmitterComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.tiled.GameObject;

public class SmokeSource implements AdvancedBlueprint<GameObject> {
    @Override
    public Entity assembleFrom(GameObject source, IdPool idPool) {
        return new Entity()
            .bounds(Bounds.atPosition(source.position(), 16,16))
            .add(new SmokeEmitterComponent(0.5, Color.WHITE, Vector.x(50)), config -> config.velocityTurbulenceRange = Angle.degrees(359));
    }
}
