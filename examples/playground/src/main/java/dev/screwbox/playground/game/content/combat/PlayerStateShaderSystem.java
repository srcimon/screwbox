package dev.screwbox.playground.game.content.combat;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.ShaderSetup;
import dev.screwbox.playground.design.Shaders;
import dev.screwbox.playground.game.content.health.HealthComponent;

public class PlayerStateShaderSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.of(RenderComponent.class, HealthComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var player : engine.environment().fetchAll(PLAYERS)) {
            final var renderComponent = player.get(RenderComponent.class);
            if (player.get(HealthComponent.class).lastHit.isAfter(Duration.ofMillis(-250).addTo(engine.loop().time()))) {
                if (renderComponent.options.shaderSetup() == null) {
                    renderComponent.options = renderComponent.options.shaderSetup(Shaders.HURT.get().offset(engine.loop().time()));
                }
            } else {
                renderComponent.options = renderComponent.options.shaderSetup((ShaderSetup) null);
            }
        }
    }
}
