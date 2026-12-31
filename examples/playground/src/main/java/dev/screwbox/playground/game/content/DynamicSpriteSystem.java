package dev.screwbox.playground.game.content;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.humans.HumanAttackComponent;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class DynamicSpriteSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.of(PhysicsComponent.class, DynamicSpriteComponent.class, RenderComponent.class, WeaponComponent.class);

    private enum State {
        STANDING_FRONT,
        STANDING_LEFT_FRONT,
        STANDING_RIGHT_FRONT,
        STANDING_BACK,
        STANDING_LEFT_BACK,
        STANDING_RIGHT_BACK,
        STANDING_LEFT,
        STANDING_RIGHT,
        WALKING_FRONT,
        WALKING_LEFT_FRONT,
        WALKING_RIGHT_FRONT,
        WALKING_BACK,
        WALKING_LEFT_BACK,
        WALKING_RIGHT_BACK,
        WALKING_LEFT,
        WALKING_RIGHT,
    }

    @Override
    public void update(Engine engine) {
        for (final var player : engine.environment().fetchAll(PLAYERS)) {
            final var velocity = player.get(PhysicsComponent.class).velocity;
            final var config = player.get(DynamicSpriteComponent.class);

            var humanAttackComponent = player.get(HumanAttackComponent.class);
            final var weaponDirection = nonNull(humanAttackComponent) && humanAttackComponent.useMouse ?
                player.get(WeaponComponent.class).direction
                : null;
            final var state = fetchSprite(velocity, config, weaponDirection);
            player.get(RenderComponent.class).sprite = config.tileset.findByName(state);
            if (!velocity.isZero()) {
                config.velocity = velocity;
            }
        }
    }

    private State fetchSprite(Vector velocity, DynamicSpriteComponent config, Angle weaponDirection) {
        // walking
        if (!velocity.isZero()) {
            if (velocity.y() > 0) {
                if (velocity.x() < 0) {
                    return State.WALKING_LEFT_FRONT;
                }
                if (velocity.x() > 0) {
                    return State.WALKING_RIGHT_FRONT;
                }
                return State.WALKING_FRONT;
            }
            if (velocity.y() < 0) {
                if (velocity.x() < 0) {
                    return State.WALKING_LEFT_BACK;
                }
                if (velocity.x() > 0) {
                    return State.WALKING_RIGHT_BACK;
                }
                return State.WALKING_BACK;
            }
            if (velocity.x() > 0) {
                return State.WALKING_RIGHT;
            }
            if (velocity.x() < 0) {
                return State.WALKING_LEFT;
            }
        }

        // standing using weapon direction
        if (nonNull(weaponDirection)) {
            if (weaponDirection.degrees() > 315) {
                return State.STANDING_BACK;
            }
            if (weaponDirection.degrees() > 270) {
                return State.STANDING_LEFT_BACK;
            }
            if (weaponDirection.degrees() > 225) {
                return State.STANDING_LEFT;
            }
            if (weaponDirection.degrees() > 180) {
                return State.STANDING_LEFT_FRONT;
            }
            if (weaponDirection.degrees() > 135) {
                return State.STANDING_FRONT;
            }
            if (weaponDirection.degrees() > 90) {
                return State.STANDING_RIGHT_FRONT;
            }
            if (weaponDirection.degrees() > 45) {
                return State.STANDING_RIGHT;
            }
            return State.STANDING_RIGHT_BACK;
        }

        // standing
        if (isNull(config.velocity)) {
            return State.STANDING_FRONT;
        }
        if (config.velocity.y() < 0) {
            if (config.velocity.x() == 0) {
                return State.STANDING_BACK;
            }
            if (config.velocity.x() > 0) {
                return State.STANDING_RIGHT_BACK;
            }
            if (config.velocity.x() < 0) {
                return State.STANDING_LEFT_BACK;
            }
        }
        if (config.velocity.y() > 0) {
            if (config.velocity.x() == 0) {
                return State.STANDING_FRONT;
            }
            if (config.velocity.x() > 0) {
                return State.STANDING_RIGHT_FRONT;
            }
            if (config.velocity.x() < 0) {
                return State.STANDING_LEFT_FRONT;
            }
        }
        if (config.velocity.x() > 0) {
            return State.STANDING_RIGHT;
        }
        if (config.velocity.x() < 0) {
            return State.STANDING_LEFT;
        }

        return State.STANDING_FRONT;
    }

}
