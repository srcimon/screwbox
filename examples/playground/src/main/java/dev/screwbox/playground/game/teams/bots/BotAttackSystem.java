package dev.screwbox.playground.game.teams.bots;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.attacks.AttackIntentComponent;
import dev.screwbox.playground.game.teams.attacks.WeaponStateComponent;

public class BotAttackSystem implements EntitySystem {

    private static final Archetype ATTACKERS = Archetype.ofSpacial(WeaponStateComponent.class, PlayerComponent.class, BotComponent.class);
    private static final Archetype TARGETS = Archetype.ofSpacial(PlayerComponent.class, PhysicsComponent.class);

    @Override
    public void update(Engine engine) {
        final var attackers = engine.environment().fetchAll(ATTACKERS);
        final var targets = engine.environment().fetchAll(TARGETS);

        for (final var attacker : attackers) {
            if (!attacker.hasComponent(AttackIntentComponent.class)) {
                var config = attacker.get(WeaponStateComponent.class);
                var botConfig = attacker.get(BotComponent.class);
                var memberConfig = attacker.get(PlayerComponent.class);
                for (final var target : targets.stream().filter(target -> target.get(PlayerComponent.class).teamId != memberConfig.teamId).toList()) {
                    if (attacker.position().distanceTo(target.position()) < botConfig.range) {
                        final var leadPoistion = target.position().add(target.get(PhysicsComponent.class).velocity.multiply(0.5));
                        boolean isFree = engine.navigation().raycastFrom(attacker.position())
                            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                            .ignoringEntities(target, attacker)
                            .castingTo(leadPoistion)
                            .noHit();
                        if (isFree && config.reloadScheduler.isTick(engine.loop().time())) {
                            attacker.add(new AttackIntentComponent(leadPoistion.subtract(attacker.position())));
                        }
                    }
                }
            }
        }
    }

}
