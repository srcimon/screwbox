package dev.screwbox.playground.game.teams.bots;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.combat.AttackIntentComponent;
import dev.screwbox.playground.game.teams.combat.EquippedWeaponComponent;

import java.util.List;

public class BotAttackSystem implements EntitySystem {

    private static final Archetype ATTACKERS = Archetype.ofSpacial(EquippedWeaponComponent.class, PlayerComponent.class, BotComponent.class);
    private static final Archetype TARGETS = Archetype.ofSpacial(PlayerComponent.class, PhysicsComponent.class);

    @Override
    public void update(Engine engine) {
        final var attackers = engine.environment().fetchAll(ATTACKERS);
        final var targets = engine.environment().fetchAll(TARGETS);

        for (final var attacker : attackers) {
            processAttacker(engine, attacker, targets);
        }
    }

    private static void processAttacker(Engine engine, Entity attacker, List<Entity> targets) {
        if (!attacker.hasComponent(AttackIntentComponent.class)) {
            final var weapon = attacker.get(EquippedWeaponComponent.class);
            if (weapon.isReady) {
                var botConfig = attacker.get(BotComponent.class);
                var memberConfig = attacker.get(PlayerComponent.class);
                for (final var target : targets.stream().filter(target -> target.get(PlayerComponent.class).teamId != memberConfig.teamId).toList()) {
                    if (attacker.position().distance(target.position()) < botConfig.range) {
                        final var leadPoistion = target.position().add(target.get(PhysicsComponent.class).velocity.multiply(0.5));
                        final var isFree = engine.navigation().raycastFrom(attacker.position())
                            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                            .ignoringEntities(target, attacker)
                            .castingTo(leadPoistion)
                            .noHit();
                        if (isFree) {
                            Vector direction = leadPoistion.subtract(attacker.position());
                            attacker.get(EquippedWeaponComponent.class).direction = Angle.ofVector(direction.invert());
                            attacker.add(new AttackIntentComponent(direction));
                            return;
                        }
                    }
                }
            }
        }
    }

}
