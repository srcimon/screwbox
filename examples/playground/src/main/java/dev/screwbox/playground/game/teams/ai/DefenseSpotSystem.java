package dev.screwbox.playground.game.teams.ai;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.keyboard.Key;
import dev.screwbox.core.utils.Scheduler;
import dev.screwbox.playground.game.teams.BotComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;

import java.util.List;

public class DefenseSpotSystem implements EntitySystem {
    private final Archetype BOTS = Archetype.ofSpacial(BotComponent.class);
    private final Archetype DEFENSE_SPOTS = Archetype.ofSpacial(DefenseSpotComponent.class);

    private static final Scheduler SCHEDULER = Scheduler.ofMillis(100);

    @Override
    public void update(Engine engine) {
        if (SCHEDULER.isTick(engine.loop().time())) {
            final var bots = engine.environment().fetchAll(BOTS);
            for (final var spot : engine.environment().fetchAll(DEFENSE_SPOTS)) {
                var config = spot.get(DefenseSpotComponent.class);
                config.occupantId = updateOccupancy(spot, bots, config);
            }
        }
    }

    private static Integer updateOccupancy(Entity spot, List<Entity> bots, DefenseSpotComponent config) {
        for (final var bot : bots) {
            if (bot.intersects(spot) && bot.get(PlayerComponent.class).teamId == config.teamId) {
                return bot.forceId();
            }
        }
        return null;
    }
}
