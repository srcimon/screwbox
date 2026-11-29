package dev.screwbox.playground.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.prototype.AiObjective;

public class StealFlagObjective implements AiObjective {

    @Override
    public Archetype targets() {
        return Archetype.of(FlagComponent.class);
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        final var team = bot.get(PlayerComponent.class).teamId;

        return !bot.hasComponent(FlagCarrierComponent.class)
               && target.get(CaptureZoneComponent.class).teamId != team
               && !target.get(FlagComponent.class).isStolen;
    }

    @Override
    public int priority() {
        return 10;
    }

    @Override
    public int stickynessBonus() {
        return 0;
    }
}
