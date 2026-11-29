package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.ai.DefenseSpotComponent;

public class DefendAlliedBaseObjective implements AiObjective {

    private static final Archetype DEFENSE_SPOTS = Archetype.ofSpacial(DefenseSpotComponent.class);

    @Override
    public Archetype candidateIdentifier() {
        return DEFENSE_SPOTS;
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        Integer occupantId = target.get(DefenseSpotComponent.class).occupantId;
        return bot.get(PlayerComponent.class).teamId == target.get(DefenseSpotComponent.class).teamId
               && (occupantId == null || occupantId == bot.forceId());
    }

    @Override
    public int priority(boolean isNearby) {
        return 10;
    }

    @Override
    public int stickynessBonus() {
        return 10;
    }
}
