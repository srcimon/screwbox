package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.DefensePositionComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class DefendAlliedBaseObjective implements AiObjective {

    @Override
    public Archetype targets() {
        return Archetype.ofSpacial(DefensePositionComponent.class);
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        return bot.get(PlayerComponent.class).teamId == target.get(DefensePositionComponent.class).teamId;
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
