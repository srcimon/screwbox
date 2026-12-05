package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Duration;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.light.GlowComponent;
import dev.screwbox.core.environment.light.PointLightComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.playground.game.pickups.PickupComponent;
import dev.screwbox.playground.game.pickups.PickupType;
import dev.screwbox.tiled.GameObject;
import dev.screwbox.tiled.Tileset;

public class Pickup implements Blueprint<GameObject> {

    private static final Asset<Sprite> SPRITE = Tileset.spriteAssetFromJson("tilesets/pickups.json", "health");

    //TODO handle pickup types
    @Override
    public Entity assembleFrom(GameObject object) {
        final var type = object.properties().getEnum("type", PickupType.class);

        return new Entity(object.id()).name("pickup (%s)".formatted(type))
            .bounds(Bounds.atPosition(object.position(), 16, 16))
            .add(new PointLightComponent(40, Color.DARK_RED.opacity(0.5)))
            .add(new PickupComponent(), pickup -> {
                pickup.type = type;
                pickup.respawnDuration = Duration.ofSeconds(5);//TODO longer!
            })
            .add(new GlowComponent(20, Color.RED.opacity(0.3)))
            .add(new RenderComponent(SPRITE, object.layer().order()));
    }
}
