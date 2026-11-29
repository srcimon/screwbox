package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ai.PathMovementComponent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class AiObjectiveSystem implements EntitySystem {

    private static final Random RANDOM = new Random();

    private static final Archetype BOTS = Archetype.ofSpacial(AiObjectiveComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var bot : engine.environment().fetchAll(BOTS)) {
            final var config = bot.get(AiObjectiveComponent.class);
            final var target = bot.get(PathMovementComponent.class).targetId;
            final boolean isMissingTarget = target == null || !engine.environment().hasId(target);
            if (isMissingTarget || config.scheduler.isTick(engine.loop().time()) ||
                (config.activeObjective != null && !config.activeObjective.matches(bot, engine.environment().fetchById(bot.get(PathMovementComponent.class).targetId), engine))) {
                updateObjective(bot, config, engine);
            }
        }
    }

    record Candiate(Entity target, int priority, double distance, AiObjective source) {

    }

    private void updateObjective(Entity bot, AiObjectiveComponent config, Engine engine) {
        boolean hasActiveObjective = Objects.isNull(config.activeObjective);
        int stickynessBonus = hasActiveObjective ? 0 : config.activeObjective.stickynessBonus();
        int currentPriority = (hasActiveObjective ? 0 : config.activeObjective.priority())
                              + stickynessBonus;

        List<Candiate> candidates = new ArrayList<>();
        for (final var objective : config.objectives) {
//            if (objective.priority() >= currentPriority) {
                var targets = engine.environment().fetchAll(objective.targets());
                for (final var target : targets) {
                    if (objective.matches(bot, target, engine)) {
                        int bonus = objective == config.activeObjective ? stickynessBonus : 0;
                        int random = config.priorityRandomness == 0 ? 0 : RANDOM.nextInt(-config.priorityRandomness, config.priorityRandomness);
                        candidates.add(new Candiate(target, objective.priority() + bonus + random, -1* /*sorting*/ target.position().distanceTo(bot.position()), objective));
                    }
                }
//            }
        }
        //TODO just find last not sort because of performance
        if (!candidates.isEmpty()) {
            candidates.sort(Comparator.comparing(Candiate::priority).thenComparing(Candiate::distance));//TODO speed up or simply skip distance?
            var winner = candidates.getLast();
            config.activeObjective = winner.source;
            bot.get(PathMovementComponent.class).targetId = winner.target.forceId();
        } else {
            config.activeObjective = null;
            bot.get(PathMovementComponent.class).targetId = null;
        }
    }
    //TODO make distance more important?
}
