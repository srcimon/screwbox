package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;

import static dev.screwbox.core.environment.Order.PRESENTATION_WORLD;

@ExecutionOrder(PRESENTATION_WORLD)
public class RenderWeaponSystem implements EntitySystem {

    private static final Archetype ARMED = Archetype.ofSpacial(EquippedWeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var entity : engine.environment().fetchAll(ARMED)) {
            if (engine.graphics().isVisible(entity.bounds().scale(2))) {
                final var weapon = entity.get(EquippedWeaponComponent.class);
                final boolean isBehind = weapon.direction.degrees() >= 315 || weapon.direction.degrees() <= 45;
                Vector renderOrigin = weapon.direction.addDegrees(-90)
                    .rotateAroundCenter(entity.position(), entity.position().addX(weapon.length / 2.0))
                    .add(-weapon.weaponSprite.width() / 2.0, -weapon.weaponSprite.height() / 2.0)
                    .addY(-4);
                boolean isFlipped = weapon.direction.degrees() >= 180 && weapon.direction.degrees() <= Angle.MAX_DEGREES;
                engine.graphics().world().drawSprite(weapon.weaponSprite, renderOrigin, SpriteDrawOptions.originalSize()
                    .flippedVertical(isFlipped)
                    .rotation(weapon.direction.addDegrees(-90))
                    .drawOrder(weapon.drawOrder - (isBehind ? 2 : 0)));
            }
        }
    }
}
