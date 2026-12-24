package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.playground.game.teams.combat.EquippedWeaponComponent;
import dev.screwbox.playground.game.teams.humans.HumanAttackComponent;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class DynamicSpriteSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.of(PhysicsComponent.class, DynamicSpriteComponent.class, RenderComponent.class, EquippedWeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var player : engine.environment().fetchAll(PLAYERS)) {
            final var velocity = player.get(PhysicsComponent.class).velocity;
            final var config = player.get(DynamicSpriteComponent.class);

            var humanAttackComponent = player.get(HumanAttackComponent.class);
            final var weaponDirection = nonNull(humanAttackComponent) && humanAttackComponent.useMouse ?
                player.get(EquippedWeaponComponent.class).direction
                : null;
            player.get(RenderComponent.class).sprite = fetchSprite(velocity, config, weaponDirection);
            if (!velocity.isZero()) {
                config.velocity = velocity;
            }
        }
    }

    private Sprite fetchSprite(Vector velocity, DynamicSpriteComponent config, Angle weaponDirection) {
        // walking
        if (!velocity.isZero()) {
            if (velocity.y() > 0) {
                if (velocity.x() < 0) {
                    return config.walkingLeftFront;
                }
                if (velocity.x() > 0) {
                    return config.walkingRightFront;
                }
               return config.walkingFront;
            }
            if (velocity.y() < 0) {
                if (velocity.x() < 0) {
                    return config.walkingLeftBack;
                }
                if (velocity.x() > 0) {
                    return config.walkingRightBack;
                }
                return config.walkingBack;
            }
            //TODO implement other directions
            if (velocity.x() > 0) {
                return config.walkingRight;
            }
            if (velocity.x() < 0) {
                return config.walkingLeft;
            }
        }

        // standing using weapon direction
        if (nonNull(weaponDirection)) {
            if (weaponDirection.degrees() > 315) {
                return config.standingBack;
            }
            if (weaponDirection.degrees() > 270) {
                return config.standingLeftBack;
            }
            if (weaponDirection.degrees() > 225) {
                return config.standingLeft;
            }
            if (weaponDirection.degrees() > 180) {
                return config.standingLeftFront;
            }
            if (weaponDirection.degrees() > 135) {
                return config.standingFront;
            }
            if (weaponDirection.degrees() > 90) {
                return config.standingRightFront;
            }
            if (weaponDirection.degrees() > 45) {
                return config.standingRight;
            }
            return config.standingRightBack;
        }

        // standing
        if(isNull(config.velocity)) {
            return config.standingFront;
        }
        if (config.velocity.y() < 0) {
            if (config.velocity.x() == 0) {
                return config.standingBack;
            }
            if (config.velocity.x() > 0) {
                return config.standingRightBack;
            }
            if (config.velocity.x() < 0) {
                return config.standingLeftBack;
            }
        }
        if (config.velocity.y() > 0) {
            if (config.velocity.x() == 0) {
                return config.standingFront;
            }
            if (config.velocity.x() > 0) {
                return config.standingRightFront;
            }
            if (config.velocity.x() < 0) {
                return config.standingLeftFront;
            }
        }
        if (config.velocity.x() > 0) {
            return config.standingRight;
        }
        if (config.velocity.x() < 0) {
            return config.standingLeft;
        }


        return config.standingFront;
    }

}
