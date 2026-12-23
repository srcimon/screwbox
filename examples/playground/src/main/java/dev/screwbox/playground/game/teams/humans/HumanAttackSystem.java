package dev.screwbox.playground.game.teams.humans;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.playground.game.teams.combat.AttackIntentComponent;
import dev.screwbox.playground.game.teams.combat.EquippedWeaponComponent;

public class HumanAttackSystem implements EntitySystem {

    private static final Archetype ATTACKERS = Archetype.ofSpacial(EquippedWeaponComponent.class, HumanAttackComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var attacker : engine.environment().fetchAll(ATTACKERS)) {
            var weapon = attacker.get(EquippedWeaponComponent.class);
            var controls = attacker.get(HumanAttackComponent.class);
            Vector velocity = engine.keyboard().fourKeyMovement(controls.leftAlias, controls.rightAlias, controls.upAlias, controls.downAlias, 1);
            if (velocity.isZero() && controls.useMouse) {
                velocity = engine.mouse().position().subtract(attacker.position());
                attacker.get(EquippedWeaponComponent.class).direction = Angle.ofVector(velocity);
                if (engine.mouse().isDownLeft() && weapon.isReady) {
                    attacker.addIfNotPresent(new AttackIntentComponent(velocity));
                }
            } else if (!velocity.isZero()) {
                attacker.get(EquippedWeaponComponent.class).direction = Angle.ofVector(velocity);
                if (weapon.isReady) {
                    attacker.addIfNotPresent(new AttackIntentComponent(velocity));
                }
            }
        }
    }
}

