package dev.screwbox.core.environment.navigation;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Engine;
import dev.screwbox.core.HasBounds;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.navigation.Navigation;

import java.util.ArrayList;
import java.util.List;

import static dev.screwbox.core.environment.Order.PREPARATION;

/**
 * Will constantly update the {@link Navigation#navigationRegion()} to enable pathfinding in an ever chaniging
 * {@link Environment}.
 */
@ExecutionOrder(PREPARATION)
public class NavigationSystem implements EntitySystem {

    private static final Archetype OBSTACLES = Archetype.ofSpacial(ObstacleComponent.class);
    private static final Archetype AVOIDANCE = Archetype.ofSpacial(AvoidanceComponent.class);

    @Override
    public void update(final Engine engine) {
        if (engine.async().hasNoActiveTask(NavigationSystem.class)) {
            engine.environment().tryFetchSingleton(NavigationRegionComponent.class).ifPresent(region -> {
                if (region.get(NavigationRegionComponent.class).updateInterval.isTick(engine.loop().time())) {
                    final List<Entity> obstacleEntities = engine.environment().fetchAll(OBSTACLES);
                    final List<Entity> avoidanceEntities = engine.environment().fetchAll(AVOIDANCE);
                    engine.async().run(NavigationSystem.class, () -> {
                        final List<Bounds> obstacles = toBounds(obstacleEntities);
                        final List<Bounds> avoidances = toBounds(avoidanceEntities);
                        engine.navigation().setNavigationRegion(region.bounds(), obstacles, avoidances);
                    });
                }
            });
        }
    }

    private static List<Bounds> toBounds(final List<? extends HasBounds> items) {
        final List<Bounds> bounds = new ArrayList<>(items.size());
        for (final var item : items) {
            bounds.add(item.bounds());
        }
        return bounds;
    }
}
