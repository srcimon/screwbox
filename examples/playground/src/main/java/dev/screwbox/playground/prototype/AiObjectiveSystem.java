package dev.screwbox.playground.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ai.PathMovementComponent;

import java.util.Objects;

public class AiObjectiveSystem implements EntitySystem {

    private static final Archetype BOTS = Archetype.of(AiObjectiveComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var bot : engine.environment().fetchAll(BOTS)) {
            final var config = bot.get(AiObjectiveComponent.class);
            final var target = bot.get(PathMovementComponent.class).targetId;
            final boolean isMissingTarget = target == null || !engine.environment().hasId(target);
            if (isMissingTarget || config.scheduler.isTick(engine.loop().time())) {
                var newObjective = updateObjective(bot, config, engine);

            }
        }
    }

    private AiObjective updateObjective(Entity bot, AiObjectiveComponent config, Engine engine) {
        boolean hasActiveObjective = Objects.isNull(config.activeObjective);
        int currentPriority = (hasActiveObjective ? 0 : config.activeObjective.priority())
                              + (hasActiveObjective ? 0 : config.activeObjective.stickynessBonus());
        AiObjective result = config.activeObjective;

        for (final var objective : config.objectives) {
            if (objective.priority() > currentPriority) {
                var targets = engine.environment().fetchAll(objective.targets());
                for (final var target : targets) {
                    if(objective.matches(bot, target, engine)) {
                        result = objective;
                    }
                }
            }
        }
        return result;
    }
}
