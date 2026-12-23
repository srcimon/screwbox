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

public class DynamicSpriteSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.of(PhysicsComponent.class, DynamicSpriteComponent.class, RenderComponent.class, EquippedWeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var player : engine.environment().fetchAll(PLAYERS)) {
            final var velocity = player.get(PhysicsComponent.class).velocity;
            final var config = player.get(DynamicSpriteComponent.class);
            player.get(RenderComponent.class).sprite = fetchSprite(velocity, config);
            if(!velocity.isZero()) {
                config.velocity = velocity;
            }
        }
    }

    private Sprite fetchSprite(Vector velocity, DynamicSpriteComponent config) {
        if(config.velocity == null) {
            return config.standingFront;
        }
        // walking
        if (!velocity.isZero()) {
            //TODO implement other directions
            if (velocity.x() > 0) {
                return config.walkingRight;
            }
            if (velocity.x() < 0) {
                return config.walkingLeft;
            }
        }

        // standing
        if (config.velocity.y() < 0) {
            if (config.velocity.x()==0) {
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
            if (config.velocity.x()==0) {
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
