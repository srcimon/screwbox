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

import java.nio.file.WatchEvent;

import static dev.screwbox.core.environment.Order.DEBUG_OVERLAY;
import static dev.screwbox.core.environment.Order.PRESENTATION_WORLD;

@ExecutionOrder(PRESENTATION_WORLD)
public class RenderWeaponSystem implements EntitySystem {

    private static final Archetype ARMED = Archetype.ofSpacial(EquippedWeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var entity : engine.environment().fetchAll(ARMED)) {
            final var weapon = entity.get(EquippedWeaponComponent.class);
            var weaponPoint = weapon.direction.addDegrees(90).rotateAroundCenter(entity.position(), entity.position().addX(10));
            engine.graphics().world().drawRectangle(Bounds.atOrigin(weaponPoint, 1,1), RectangleDrawOptions.filled(Color.WHITE).drawOrder(DEBUG_OVERLAY.drawOrder()));
            engine.graphics().world().drawSprite(weapon.sprite, weaponPoint, SpriteDrawOptions.originalSize().rotation(weapon.direction.addDegrees(90)).drawOrder(weapon.drawOrder));
        }
    }
}
