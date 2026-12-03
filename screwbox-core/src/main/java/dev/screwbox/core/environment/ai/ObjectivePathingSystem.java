package dev.screwbox.core.environment.ai;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static java.util.Objects.isNull;

/**
 * Processes all {@link Entity entities} with an {@link ObjectivePathingComponent} and a {@link PathMovementComponent}.
 *
 * @since 4.42.0
 */
public class ObjectivePathingSystem implements EntitySystem {

    private record Candiate(Entity target, int priority, double distance, Objective objective) {

    }

    private static final Random RANDOM = new Random();
    private static final Archetype BOTS = Archetype.ofSpacial(ObjectivePathingComponent.class, PathMovementComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var bot : engine.environment().fetchAll(BOTS)) {
            final var config = bot.get(ObjectivePathingComponent.class);
            final var target = bot.get(PathMovementComponent.class).targetId;
            final boolean isMissingTarget = isNull(target) || !engine.environment().hasId(target);
            if (isMissingTarget || config.scheduler.isTick(engine.loop().time()) ||
                (config.activeObjective != null && !config.activeObjective.isMatch(bot, engine.environment().fetchById(bot.get(PathMovementComponent.class).targetId)))) {
                updateObjective(bot, config, engine.environment());
            }
        }
    }

    private void updateObjective(Entity bot, ObjectivePathingComponent config, Environment environment) {
        List<Candiate> candidates = identifyCandidates(bot, config, environment);
        Candiate bestCandidate = selectBestCandidate(candidates);

        if (bestCandidate == null) {
            config.activeObjective = null;
            bot.get(PathMovementComponent.class).targetId = null;
        } else {
            config.activeObjective = bestCandidate.objective;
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

    private static List<Candiate> identifyCandidates(Entity bot, ObjectivePathingComponent config, Environment environment) {
        boolean hasActiveObjective = isNull(config.activeObjective);
        int stickynessBonus = hasActiveObjective ? 0 : config.activeObjective.stickyness();

        final List<Candiate> candidates = new ArrayList<>();
        for (final var objective : config.objectives) {
            int random = config.priorityRandomness == 0 ? 0 : RANDOM.nextInt(-config.priorityRandomness, config.priorityRandomness);
            var targets = environment.fetchAll(objective.target());
            for (final var target : targets) {

                if (objective.isMatch(bot, target)) {
                    int bonus = objective == config.activeObjective ? stickynessBonus : 0;
                    final double distance = target.position().distanceTo(bot.position());
                    final boolean isWithinCloseRange = distance < config.closeRangeRadius;
                    final int priority = (isWithinCloseRange ? objective.closeRangePriority() : objective.longRangePriority()) + bonus + random;
                    candidates.add(new Candiate(target, priority, distance, objective));
                }
            }
        }
        return candidates;
    }
}
