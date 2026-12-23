package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Sprite;

public class DynamicSpriteSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.of(PhysicsComponent.class, DynamicSpriteComponent.class, RenderComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var player : engine.environment().fetchAll(PLAYERS)) {
            final var velocity = player.get(PhysicsComponent.class).velocity;
            final var config = player.get(DynamicSpriteComponent.class);
            player.get(RenderComponent.class).sprite = fetchSprite(velocity, config);

            if (!velocity.isZero()) {
                config.velocity = velocity;
            }
        }
    }

    private Sprite fetchSprite(Vector currentVelocity, DynamicSpriteComponent config) {
        if(!currentVelocity.isZero()) {
            if (config.velocity.x() > 0) {
                return config.walkingRight;
            }
            if (config.velocity.x() < 0) {
                return config.walkingLeft;
            }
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
