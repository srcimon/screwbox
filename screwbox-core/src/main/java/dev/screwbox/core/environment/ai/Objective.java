package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Will be evaluated when deciding where to set the next movement goal.
 *
 * @param target             target archetype that will be searched for
 * @param longRangePriority  priority of the objective when target entity is out of {@link ObjectivePathingComponent#closeRangeRadius close range}
 * @param closeRangePriority priority of the objective when target entity is within {@link ObjectivePathingComponent#closeRangeRadius close range}
 * @param stickyness         bonus for the {@link ObjectivePathingComponent#activeObjective} when deciding what to do next
 * @param filters            filters {@link Entity entities} of the target archetyped that should be ignored
 * @param name               name of the {@link Objective} used for debugging purposses
 * @since 4.42.0
 */
public record Objective(
    Archetype target,
    int longRangePriority,
    int closeRangePriority,
    int stickyness,
    String name,
    List<Filter> filters) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Filters {@link Entity entities} that should not be targetet.
     */
    @FunctionalInterface
    public interface Filter extends BiPredicate<Entity, Entity>, Serializable {
        @Override
        boolean test(Entity bot, Entity target);
    }

    /**
     * Creates a new instance for a target that must have the specified {@link Component components}.
     */
    @SafeVarargs
    public static Objective targetClasses(final Class<? extends Component>... targetClasses) {
        return new Objective(Archetype.of(targetClasses), 0, 0, 0, "unnamed", new ArrayList<>());
    }

    /**
     * Sets the priority of the objective when target entity is out of {@link ObjectivePathingComponent#closeRangeRadius close range}.
     */
    public Objective longRangePriority(final int longRangePriority) {
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, name, filters);
    }

    /**
     * Sets the priority of the objective when target entity is within {@link ObjectivePathingComponent#closeRangeRadius long range}.
     */
    public Objective closeRangePriority(final int closeRangePriority) {
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, name, filters);
    }

    /**
     * Sets the bonus for the {@link ObjectivePathingComponent#activeObjective} when deciding what to do next.
     */
    public Objective stickyness(final int stickyness) {
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, name, filters);
    }

    /**
     * Sets the priority for {@link ObjectivePathingComponent#closeRangeRadius long range} and
     * {@link ObjectivePathingComponent#closeRangeRadius close range} to the same value.
     */
    public Objective priority(final int priority) {
        return new Objective(target, priority, priority, stickyness, name, filters);
    }


    /**
     * Sets the name of the {@link Objective}.
     */
    public Objective name(final String name) {//TODO make this the static constructor
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, name, filters);
    }

    /**
     * Adds a filter that filters {@link Entity entities} that should not be targeted.
     */
    public Objective where(Filter filter) {
        filters.add(filter);
        return this;
    }

    /**
     * Checks if the specified {@link Entity target} is a match for this {@link Objective}. Does not check the target
     * archetype.
     */
    public boolean isMatch(final Entity bot, final Entity target) {
        for (final var filter : filters) {
            if (!filter.test(bot, target)) {
                return false;
            }
        }
        return true;
    }
}
