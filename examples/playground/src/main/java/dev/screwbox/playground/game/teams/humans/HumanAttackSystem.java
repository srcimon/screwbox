package dev.screwbox.playground.game.teams.humans;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.playground.game.teams.attacks.AttackIntentComponent;
import dev.screwbox.playground.game.teams.attacks.WeaponComponent;

public class HumanAttackSystem implements EntitySystem {

    private static final Archetype ATTACKERS = Archetype.ofSpacial(WeaponComponent.class, HumanAttackComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var attacker : engine.environment().fetchAll(ATTACKERS)) {
            var weapon = attacker.get(WeaponComponent.class);
            if (weapon.isReady) {
                var controls = attacker.get(HumanAttackComponent.class);
                Vector velocity = engine.keyboard().fourKeyMovement(controls.leftAlias, controls.rightAlias, controls.upAlias, controls.downAlias, 120);
                if (engine.mouse().isDownLeft()) {
                    velocity = engine.mouse().position().subtract(attacker.position()).length(120);
                }
                if (!velocity.isZero()) {
                    attacker.addIfNotPresent(new AttackIntentComponent(velocity));
                }
            }
        }
    }
}

