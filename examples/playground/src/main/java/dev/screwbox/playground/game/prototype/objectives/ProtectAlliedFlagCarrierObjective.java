package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class ProtectAlliedFlagCarrierObjective implements AiObjective {

    @Override
    public Archetype targets() {
        return Archetype.ofSpacial(FlagCarrierComponent.class);
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        return target.hasComponent(FlagCarrierComponent.class)
               && target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId;

    }

    @Override
    public int priority() {
        return 60;
    }

    @Override
    public int stickynessBonus() {
        return 10;
    }
}
