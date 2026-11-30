package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.environment.ai.PathMovementComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class AiObjectiveSystem implements EntitySystem {

    private record Candiate(Entity target, int priority, double distance, AiObjective source) {

    }

    private static final Random RANDOM = new Random();
    private static final Archetype BOTS = Archetype.ofSpacial(AiObjectiveComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var bot : engine.environment().fetchAll(BOTS)) {
            final var config = bot.get(AiObjectiveComponent.class);
            final var target = bot.get(PathMovementComponent.class).targetId;
            final boolean isMissingTarget = target == null || !engine.environment().hasId(target);
            if (isMissingTarget || config.scheduler.isTick(engine.loop().time()) ||
                (config.activeObjective != null && !isMatch(config.activeObjective,bot, engine.environment().fetchById(bot.get(PathMovementComponent.class).targetId)))) {
                updateObjective(bot, config, engine.environment());
            }
        }
    }

    private void updateObjective(Entity bot, AiObjectiveComponent config, Environment environment) {
        List<Candiate> candidates = identifyCandidates(bot, config, environment);
        Candiate bestCandidate = selectBestCandidate(candidates);

        if (bestCandidate == null) {
            config.activeObjective = null;
            bot.get(PathMovementComponent.class).targetId = null;
        } else {
            config.activeObjective = bestCandidate.source;
            bot.get(PathMovementComponent.class).targetId = bestCandidate.target.forceId();
        }
    }

    private static Candiate selectBestCandidate(List<Candiate> candidates) {
        Candiate bestCandidate = null;
        for (final var candidate : candidates) {
            if (bestCandidate == null) {
                bestCandidate = candidate;
            } else if (candidate.priority > bestCandidate.priority) {
                bestCandidate = candidate;
            } else if (candidate.priority == bestCandidate.priority && candidate.distance < bestCandidate.distance) {
                bestCandidate = candidate;
            }
        }
        return bestCandidate;
    }

    private static List<Candiate> identifyCandidates(Entity bot, AiObjectiveComponent config, Environment environment) {
        boolean hasActiveObjective = Objects.isNull(config.activeObjective);
        int stickynessBonus = hasActiveObjective ? 0 : config.activeObjective.stickyness();

        List<Candiate> candidates = new ArrayList<>();
        for (final var objective : config.objectives) {
            int random = config.priorityRandomness == 0 ? 0 : RANDOM.nextInt(-config.priorityRandomness, config.priorityRandomness);
            var targets = environment.fetchAll(objective.target());
            for (final var target : targets) {

                if (isMatch(objective, bot, target)) {
                    int bonus = objective == config.activeObjective ? stickynessBonus : 0;
                    double distance = target.position().distanceTo(bot.position());
                    boolean isWithinCloseRange = distance < config.closeRangeRadius;
                    candidates.add(new Candiate(target, (isWithinCloseRange ? objective.closeRangePriority() : objective.longRangePriority()) + bonus + random, distance, objective));
                }
            }
        }
        return candidates;
    }

    private static boolean isMatch(AiObjective objective, Entity bot, Entity target) {
        for(final var filter : objective.filters()) {
            if(!filter.test(bot, target)) {
                return false;
            }
        }
        return true;
    }
}
