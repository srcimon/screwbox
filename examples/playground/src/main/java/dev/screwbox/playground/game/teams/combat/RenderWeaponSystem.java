package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.options.RectangleDrawOptions;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;

import static dev.screwbox.core.environment.Order.DEBUG_OVERLAY;
import static dev.screwbox.core.environment.Order.PRESENTATION_WORLD;

@ExecutionOrder(PRESENTATION_WORLD)
public class RenderWeaponSystem implements EntitySystem {

    private static final Archetype ARMED = Archetype.ofSpacial(EquippedWeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var entity : engine.environment().fetchAll(ARMED)) {
            for (final var viewport : engine.graphics().viewports()) {
                //TODO intersectiontest
                final var weapon = entity.get(EquippedWeaponComponent.class);
                var weaponPoint = weapon.direction.addDegrees(90).rotateAroundCenter(entity.position(), entity.position().addX(4));
                Vector renderOrigin = weaponPoint.add(-weapon.sprite.width()/2.0, -weapon.sprite.height()/2.0);
                boolean isFlipped = weapon.direction.degrees() > 0  && weapon.direction.degrees() < 180;
                engine.graphics().world().drawSprite(weapon.sprite, renderOrigin, SpriteDrawOptions.originalSize().flippedVertical(isFlipped).rotation(weapon.direction.addDegrees(90)).drawOrder(weapon.drawOrder));
            }
        }
    }
}
