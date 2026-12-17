package dev.screwbox.core.environment.physics;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import static dev.screwbox.core.environment.Order.SIMULATION_PREPARE;

/**
 * Prevents physics {@link Entity entities} with a {@link CornerSlideComponent} to get stuck on corners of
 * {@link ColliderComponent colliders}.
 */
@ExecutionOrder(SIMULATION_PREPARE)
public class CornerSlideSystem implements EntitySystem {

    private static final Vector EPSILON_X = Vector.x(0.01);
    private static final Vector EPSILON_Y = Vector.y(0.01);
    private static final Archetype PHYSICS = Archetype.ofSpacial(CornerSlideComponent.class, PhysicsComponent.class);
    private static final Archetype COLLIDERS = Archetype.ofSpacial(ColliderComponent.class);

    private static final List<CornerCheck> CHECKS = List.of(
        new CornerCheck(velocity -> velocity.x() > 0, Bounds::topRight, Bounds::bottomRight, true),
        new CornerCheck(velocity -> velocity.x() < 0, Bounds::origin, Bounds::bottomLeft, true),
        new CornerCheck(velocity -> velocity.y() > 0, Bounds::bottomLeft, Bounds::bottomRight, false),
        new CornerCheck(velocity -> velocity.y() < 0, Bounds::origin, Bounds::topRight, false)
    );

    public void update(final Engine engine) {
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        for (final var entity : physicsEntities) {
            final var physics = entity.get(PhysicsComponent.class);
            for (final var check : CHECKS) {
                if (check.activation.test(physics.velocity)) {
                    // slightly inward to ignore flush walls
                    final Vector inset = check.isHorizontal ? EPSILON_Y : EPSILON_X;
                    final Vector currentCorner = check.corner.apply(entity.bounds()).add(inset);
                    final Vector currentCheckCorner = check.checkCorner.apply(entity.bounds()).subtract(inset);

                    check.apply(engine, entity, currentCorner, currentCheckCorner)
                        .ifPresent(slide -> slide.apply(engine, entity));
                }
            }
        }
    }

    private record Slide(Vector motion, Vector direction, Vector checkCorner, double overlap, boolean isHorizontal) {

        public void apply(Engine engine, Entity entity) {
            final var config = entity.get(CornerSlideComponent.class);
            if (Math.abs(overlap) <= config.graceDistance) {
                final boolean spaceForSlideIsFree = engine.navigation().raycastFrom(isHorizontal
                        ? checkCorner.addY(overlap)
                        : checkCorner.addX(overlap))
                    .checkingFor(COLLIDERS)
                    .ignoringEntities(entity)
                    .castRelative(motion)
                    .noHit();

                if (spaceForSlideIsFree) {
                    final double magnitude = config.velocity * engine.loop().delta();
                    entity.moveBy(direction.multiply(magnitude));
                }
            }
        }
    }

    record CornerCheck(Predicate<Vector> activation,
                       Function<Bounds, Vector> corner,
                       Function<Bounds, Vector> checkCorner,
                       boolean isHorizontal) {

        private Optional<Slide> apply(final Engine engine, final Entity entity, final Vector cornerA, final Vector cornerB) {
            final var velocity = entity.get(PhysicsComponent.class).velocity;
            final double delta = engine.loop().delta();

            final var axisMotion = isHorizontal
                ? Vector.x(velocity.x() * delta)
                : Vector.y(velocity.y() * delta);

            final var bounds = entity.bounds();

            final var hitA = engine.navigation().raycastFrom(cornerA)
                .checkingFor(COLLIDERS)
                .ignoringEntities(entity)
                .castRelative(axisMotion)
                .selectAnyEntity();

            final var hitB = engine.navigation().raycastFrom(cornerB)
                .checkingFor(COLLIDERS)
                .ignoringEntities(entity)
                .castRelative(axisMotion)
                .selectAnyEntity();

            if (hitA.isPresent() && hitB.isEmpty()) {
                final var direction = isHorizontal ? Vector.y(1) : Vector.x(1);
                if (velocity.dotProduct(direction) < 0) {
                    return Optional.empty();
                }
                final var hitBounds = hitA.get().bounds();
                final var overlap = isHorizontal ? hitBounds.maxY() - bounds.minY() : hitBounds.maxX() - bounds.minX();
                return Optional.of(new Slide(axisMotion, direction, cornerB, overlap, isHorizontal));
            }
            if (hitB.isPresent() && hitA.isEmpty()) {
                final var direction = isHorizontal ? Vector.y(-1) : Vector.x(-1);
                if (velocity.dotProduct(direction) < 0) {
                    return Optional.empty();
                }
                final var hitBounds = hitB.get().bounds();
                final var overlap = isHorizontal ? hitBounds.minY() - bounds.maxY() : hitBounds.minX() - bounds.maxX();
                return Optional.of(new Slide(axisMotion, direction, cornerA, overlap, isHorizontal));
            }
            return Optional.empty();
        }
    }

}
