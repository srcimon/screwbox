package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;

public class DynamicSpriteSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.of(PhysicsComponent.class, DynamicSpriteComponent.class, RenderComponent.class);

    @Override
    public void update(Engine engine) {
        for(final var player : engine.environment().fetchAll(PLAYERS)) {
            final var velocity =  player.get(PhysicsComponent.class).velocity;
            final var config = player.get(DynamicSpriteComponent.class);
            boolean isStanding = velocity.isZero();
            if(isStanding) {
                player.get(RenderComponent.class).sprite = config.standingFront;
            } else {
                player.get(RenderComponent.class).sprite = config.standingRight;
            }
        }
    }
}
