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

//TODO consistent nameing: get rid of deflection and nudge
@ExecutionOrder(SIMULATION_PREPARE)
public class CornerCorrectionSystem implements EntitySystem {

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
        for (final var physicsEntity : physicsEntities) {
            final var physics = physicsEntity.get(PhysicsComponent.class);

            for (final var check : CHECKS) {
                if (check.activation.test(physics.velocity)) {
                    check.checkAndCorrect(engine, physicsEntity);
                }
            }
        }
    }

    record CornerCheck(Predicate<Vector> activation,
                       Function<Bounds, Vector> corner,
                       Function<Bounds, Vector> checkCorner,
                       boolean isHorizontal) {

        public void checkAndCorrect(final Engine engine, final Entity physicsEntity) {
            final Vector currentCorner = corner.apply(physicsEntity.bounds());
            final Vector currentCheckCorner = checkCorner.apply(physicsEntity.bounds());
            Nudge nudge = getResult(engine, physicsEntity, currentCorner, currentCheckCorner, isHorizontal);
            if (nonNull(nudge)) {
                deflectNudge(engine, physicsEntity, nudge);
            }
        }

        private Nudge getResult(Engine engine, Entity entity, Vector cornerA, Vector checkCorner, boolean isHorizontal) {
            final var physics = entity.get(PhysicsComponent.class);
            final var cast = physics.velocity.multiply(engine.loop().delta());
            final var bounds = entity.bounds();

            var hitA = engine.navigation().raycastFrom(cornerA)
                .checkingFor(COLLIDERS)
                .ignoringEntities(entity)
                .casting(cast)
                .selectAnyEntity();

            var hitB = engine.navigation().raycastFrom(checkCorner)
                .checkingFor(COLLIDERS)
                .ignoringEntities(entity)
                .casting(cast)
                .selectAnyEntity();

            if (hitA.isPresent() && hitB.isEmpty()) {
                final var nudgeDir = isHorizontal ? Vector.y(1) : Vector.x(1);
                final var hitBounds = hitA.get().bounds();
                final var overlap = isHorizontal ? hitBounds.maxY() - bounds.minY() : hitBounds.maxX() - bounds.minX();
                return new Nudge(cast, nudgeDir, checkCorner, overlap);
            }
            if (hitB.isPresent() && hitA.isEmpty()) {
                final var nudgeDir = isHorizontal ? Vector.y(-1) : Vector.x(-1);
                final var hitBounds = hitB.get().bounds();
                final var overlap = isHorizontal ? hitBounds.minY() - bounds.maxY() : hitBounds.minX() - bounds.maxX();
                return new Nudge(cast, nudgeDir, cornerA, overlap);
            }
            return null;
        }

        private void deflectNudge(final Engine engine, final Entity entity, final Nudge nudge) {
            final var config = entity.get(CornerCorrectionComponent.class);
            if (Math.abs(nudge.overlap()) > config.graceDistance) {
                return;
            }

            boolean canCorrect = engine.navigation().raycastFrom(isHorizontal
                    ? nudge.checkCorner().addY(nudge.overlap())
                    : nudge.checkCorner().addX(nudge.overlap()))
                .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                .ignoringEntities(entity)
                .casting(nudge.cast())
                .noHit();

            if (canCorrect) {
                double magnitude = config.velocity * engine.loop().delta();
                entity.moveBy(nudge.direction().multiply(magnitude));
            }
        }
    }


    private record Nudge(Vector cast, Vector direction, Vector checkCorner, double overlap) {

    }

}
