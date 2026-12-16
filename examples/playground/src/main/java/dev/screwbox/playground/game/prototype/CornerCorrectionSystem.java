package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import static dev.screwbox.core.environment.Order.SIMULATION_PREPARE;
import static java.util.Objects.nonNull;
import static java.util.Objects.requireNonNull;

//TODO consistent nameing: get rid of deflection and nudge
@ExecutionOrder(SIMULATION_PREPARE)
public class CornerCorrectionSystem implements EntitySystem {

    private static final double EPSILON = 0.01;
    private static final Archetype PHYSICS = Archetype.ofSpacial(CornerCorrectionComponent.class, PhysicsComponent.class);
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
                    check.checkAndApplyCorrection(engine, entity);
                }
            }
        }
    }

    record CornerCheck(Predicate<Vector> activation,
                       Function<Bounds, Vector> corner,
                       Function<Bounds, Vector> checkCorner,
                       boolean isHorizontal) {

        public void checkAndApplyCorrection(final Engine engine, final Entity entity) {
            // slightly inward to ignore flush walls
            final Vector inset = isHorizontal ? Vector.y(EPSILON) : Vector.x(EPSILON);
            final Vector currentCorner = corner.apply(entity.bounds()).add(inset);
            final Vector currentCheckCorner = checkCorner.apply(entity.bounds()).subtract(inset);

            final var correction = checkForCorrection(engine, entity, currentCorner, currentCheckCorner);
            if (nonNull(correction)) {
                final var config = entity.get(CornerCorrectionComponent.class);
                if (Math.abs(correction.overlap()) <= config.graceDistance) {
                    final Vector testOrigin = isHorizontal
                        ? correction.checkCorner().addY(correction.overlap())
                        : correction.checkCorner().addX(correction.overlap());

                    boolean isSpaceForCorrection = engine.navigation().raycastFrom(testOrigin)
                        .checkingFor(COLLIDERS)
                        .ignoringEntities(entity)
                        .casting(correction.axisMotion())
                        .noHit();
                    if (isSpaceForCorrection) {
                        final double magnitude = config.velocity * engine.loop().delta();
                        entity.moveBy(correction.direction().multiply(magnitude));
                    }
                }
            }
        }

        private Correction checkForCorrection(final Engine engine, final Entity entity, final Vector cornerA, final Vector cornerB) {
            final var velocity = entity.get(PhysicsComponent.class).velocity;
            final double delta = engine.loop().delta();

            final var axisMotion = isHorizontal
                ? Vector.x(velocity.x() * delta)
                : Vector.y(velocity.y() * delta);

            final var bounds = entity.bounds();

            var hitA = engine.navigation().raycastFrom(cornerA)
                .checkingFor(COLLIDERS)
                .ignoringEntities(entity)
                .casting(axisMotion)
                .selectAnyEntity();

            var hitB = engine.navigation().raycastFrom(cornerB)
                .checkingFor(COLLIDERS)
                .ignoringEntities(entity)
                .casting(axisMotion)
                .selectAnyEntity();

            if (hitA.isPresent() && hitB.isEmpty()) {
                final var nudgeDir = isHorizontal ? Vector.y(1) : Vector.x(1);
                final var hitBounds = hitA.get().bounds();
                final var overlap = isHorizontal ? hitBounds.maxY() - bounds.minY() : hitBounds.maxX() - bounds.minX();
                return new Correction(axisMotion, nudgeDir, cornerB, overlap);
            }
            if (hitB.isPresent() && hitA.isEmpty()) {
                final var nudgeDir = isHorizontal ? Vector.y(-1) : Vector.x(-1);
                final var hitBounds = hitB.get().bounds();
                final var overlap = isHorizontal ? hitBounds.minY() - bounds.maxY() : hitBounds.minX() - bounds.maxX();
                return new Correction(axisMotion, nudgeDir, cornerA, overlap);
            }
            return null;
        }
    }

    private record Correction(Vector axisMotion, Vector direction, Vector checkCorner, double overlap) {

    }

}
