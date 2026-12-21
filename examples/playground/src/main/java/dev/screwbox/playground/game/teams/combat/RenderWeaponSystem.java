package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Line;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.options.LineDrawOptions;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;

import static dev.screwbox.core.environment.Order.DEBUG_OVERLAY;
import static dev.screwbox.core.environment.Order.PRESENTATION_WORLD;

@ExecutionOrder(PRESENTATION_WORLD)
public class RenderWeaponSystem implements EntitySystem {

    private static final Archetype ARMED = Archetype.ofSpacial(WeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var entity : engine.environment().fetchAll(ARMED)) {
            final var weapon = entity.get(WeaponComponent.class);
            final var render = entity.get(RenderComponent.class);
            engine.graphics().world().drawLine(weapon.direction.rotate(Line.normal(entity.position(), 50)), LineDrawOptions.color(Color.WHITE).drawOrder(DEBUG_OVERLAY.drawOrder()));
            engine.graphics().world().drawSprite(weapon.sprite, entity.position(), SpriteDrawOptions.originalSize().drawOrder(render.options.drawOrder()));
        }
    }
}
