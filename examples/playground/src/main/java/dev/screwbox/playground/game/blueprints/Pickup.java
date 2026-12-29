package dev.screwbox.playground.game.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Duration;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.light.GlowComponent;
import dev.screwbox.core.environment.light.SpotLightComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.playground.game.content.pickups.PickupAvailability;
import dev.screwbox.playground.game.content.pickups.PickupComponent;
import dev.screwbox.playground.game.content.pickups.PickupEffect;
import dev.screwbox.playground.game.content.pickups.PickupValue;
import dev.screwbox.tiled.GameObject;
import dev.screwbox.tiled.Tileset;

public class Pickup implements Blueprint<GameObject> {

    private static final Asset<Sprite> HEALTH = Tileset.spriteAssetFromJson("tilesets/pickups.json", "health");
    private static final Asset<Sprite> AMMO = Tileset.spriteAssetFromJson("tilesets/pickups.json", "ammo");

    private enum PickupType {
        HEALTH,
        AMMO
    }

    @Override
    public Entity assembleFrom(GameObject object) {
        final var type = object.properties().getEnum("type", PickupType.class);

        return new Entity(object.id()).name("pickup (%s)".formatted(type))
            .bounds(Bounds.atPosition(object.position(), 16, 16))
            .add(new PickupComponent(), pickup -> {
                pickup.availability = switch (type) {
                    case AMMO -> PickupAvailability.NOT_FULL_ON_AMMO;
                    case HEALTH -> PickupAvailability.HEALTH_IS_MISSING;
                };
                pickup.effect = switch (type) {
                    case AMMO -> PickupEffect.INCREASE_AMMO;
                    case HEALTH -> PickupEffect.INCREASE_HEALTH;
                };
                pickup.value = switch (type) {
                    case AMMO -> PickupValue.NEARLY_OUT_OF_AMMO;
                    case HEALTH -> PickupValue.HEAVILY_HURT;
                };
                pickup.respawnDuration = Duration.ofSeconds(15);
            })
            .add(new SpotLightComponent(40, switch (type) {
                case HEALTH -> Color.DARK_RED.opacity(0.3);
                case AMMO -> Color.BLUE.opacity(0.3);
            }))
            .add(new GlowComponent(20, switch (type) {
                case HEALTH -> Color.RED.opacity(0.3);
                case AMMO -> Color.BLUE.opacity(0.3);
            }))
            .add(new RenderComponent(switch (type) {
                case HEALTH -> HEALTH;
                case AMMO -> AMMO;
            }, object.layer().order()));
    }

}
