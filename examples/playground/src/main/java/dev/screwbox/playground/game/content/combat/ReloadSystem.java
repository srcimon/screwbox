package dev.screwbox.playground.game.content.combat;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;

public class ReloadSystem implements EntitySystem {

    private static final Archetype WEAPONS = Archetype.ofSpacial(WeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for (var entity : engine.environment().fetchAll(WEAPONS)) {
            final var weapon = entity.get(WeaponComponent.class);
            if (!weapon.isLoaded) {
                weapon.isLoaded = weapon.reloadScheduler.isTick(engine.loop().time());
            }
            weapon.isReady = weapon.isLoaded && weapon.amuniation > 0;
        }
    }
}
