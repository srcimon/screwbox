package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.utils.Scheduler;

public class ReloadSystem implements EntitySystem {

    private static final Archetype WEAPONS = Archetype.ofSpacial(EquippedWeaponComponent.class);
    private static final Scheduler SCHEDULER = Scheduler.ofMillis(100);

    @Override
    public void update(Engine engine) {
        if (SCHEDULER.isTick(engine.loop().time())) {
            for (var entity : engine.environment().fetchAll(WEAPONS)) {
                var weapon = entity.get(EquippedWeaponComponent.class);
                if (!weapon.isReady) {
                    weapon.isReady = weapon.reloadScheduler.isTick(engine.loop().time());
                }
            }
        }
    }
}
