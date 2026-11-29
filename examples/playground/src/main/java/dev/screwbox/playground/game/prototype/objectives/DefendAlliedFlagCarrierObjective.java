package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class DefendAlliedFlagCarrierObjective implements AiObjective {

    private static final Archetype FLAG_CARRIERS = Archetype.ofSpacial(FlagCarrierComponent.class);

    @Override
    public Archetype candidateIdentifier() {
        return FLAG_CARRIERS;
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        return target.hasComponent(FlagCarrierComponent.class)
               && target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId;

    }

    @Override
    public int priority(boolean isNearby) {
        return isNearby ? 80 : 60;
    }

    @Override
    public int stickynessBonus() {
        return 10;
    }
}
