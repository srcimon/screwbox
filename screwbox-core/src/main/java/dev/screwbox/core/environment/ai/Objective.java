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
 * @since 4.42.0
 */
public record Objective(
    Archetype target,
    int longRangePriority,
    int closeRangePriority,
    int stickyness,
    List<Filter> filters) implements Serializable {
//TODO add name

    @Serial
    private static final long serialVersionUID = 1L;

    public interface Filter extends BiPredicate<Entity, Entity>, Serializable {
        @Override
        boolean test(Entity bot, Entity target);
    }

    @SafeVarargs
    public static Objective targetClasses(final Class<? extends Component>... targetClasses) {
        return new Objective(Archetype.of(targetClasses), 0, 0, 0, new ArrayList<>());
    }

    public Objective longRangePriority(int longRangePriority) {
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, filters);
    }

    public Objective closeRangePriority(int closeRangePriority) {
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, filters);
    }

    public Objective stickyness(int stickyness) {
        return new Objective(target, longRangePriority, closeRangePriority, stickyness, filters);
    }

    public Objective priority(int priority) {
        return new Objective(target, priority, priority, stickyness, filters);
    }

    public Objective where(Filter filter) {
        filters.add(filter);
        return this;
    }

    public boolean isMatch(final Entity bot, final Entity target) {
        for (final var filter : filters) {
            if (!filter.test(bot, target)) {
                return false;
            }
        }
        return true;
    }
}
