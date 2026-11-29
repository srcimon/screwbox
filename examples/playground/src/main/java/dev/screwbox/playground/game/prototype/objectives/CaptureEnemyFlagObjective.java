package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagComponent;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class CaptureEnemyFlagObjective implements AiObjective {

    private static final Archetype FLAGS = Archetype.ofSpacial(FlagComponent.class);

    @Override
    public Archetype candidateIdentifier() {
        return FLAGS;
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        final var flag = target.get(FlagComponent.class);
        return !bot.hasComponent(FlagCarrierComponent.class)
               && flag.teamId != bot.get(PlayerComponent.class).teamId
               && !flag.isStolen;
    }

    @Override
    public int priority(boolean isNearby) {
        return isNearby ? 50 : 10;
    }

    @Override
    public int stickynessBonus() {
        return 10;
    }
}
