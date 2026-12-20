package dev.screwbox.playground.game.teams.attacks;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class ReloadSystem implements EntitySystem {

    private static final Archetype WEAPONS = Archetype.ofSpacial(WeaponComponent.class);

    @Override
    public void update(Engine engine) {
        for(var entity : engine.environment().fetchAll(WEAPONS)) {
            var weapon = entity.get(WeaponComponent.class);
            if(!weapon.isReady) {
                weapon.isReady = weapon.reloadScheduler.isTick(engine.loop().time());
            }
        }
    }
}
