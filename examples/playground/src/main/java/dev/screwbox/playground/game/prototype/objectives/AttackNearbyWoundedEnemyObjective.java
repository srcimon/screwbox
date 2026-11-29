package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

public class AttackNearbyWoundedEnemyObjective implements AiObjective {

    private static final Archetype PLAYERS = Archetype.ofSpacial(PlayerComponent.class, HealthComponent.class);

    @Override
    public Archetype candidateIdentifier() {
        return PLAYERS;
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        return target.get(HealthComponent.class).health.value() <= 0.3
               && target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId;
    }

    @Override
    public int priority(boolean isNearby) {
        return isNearby ? 20 : 0;
    }

    @Override
    public int stickynessBonus() {
        return 30;
    }
}
