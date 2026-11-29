package dev.screwbox.playground.game.prototype.objectives;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class BringEnemyFlagHomeObjective implements AiObjective {

    private static final Archetype CAPTURE_ZONES = Archetype.ofSpacial(CaptureZoneComponent.class);

    @Override
    public Archetype candidateIdentifier() {
        return CAPTURE_ZONES;
    }

    @Override
    public boolean matches(Entity bot, Entity target, Engine engine) {
        return bot.hasComponent(FlagCarrierComponent.class)
               && target.get(CaptureZoneComponent.class).teamId == bot.get(PlayerComponent.class).teamId;

    }

    @Override
    public int priority(boolean isNearby) {
        return 100;
    }

    @Override
    public int stickynessBonus() {
        return 50;
    }
}
