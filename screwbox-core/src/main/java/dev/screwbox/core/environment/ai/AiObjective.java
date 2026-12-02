package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

public record AiObjective(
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
    public static AiObjective targetClasses(final Class<? extends Component>... targetClasses) {
        return new AiObjective(Archetype.of(targetClasses), 0, 0, 0, new ArrayList<>());
    }

    public AiObjective longRangePriority(int longRangePriority) {
        return new AiObjective(target, longRangePriority, closeRangePriority, stickyness, filters);
    }

    public AiObjective closeRangePriority(int closeRangePriority) {
        return new AiObjective(target, longRangePriority, closeRangePriority, stickyness, filters);
    }

    public AiObjective stickyness(int stickyness) {
        return new AiObjective(target, longRangePriority, closeRangePriority, stickyness, filters);
    }

    public AiObjective priority(int priority) {
        return new AiObjective(target, priority, priority, stickyness, filters);
    }

    public AiObjective where(Filter filter) {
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
