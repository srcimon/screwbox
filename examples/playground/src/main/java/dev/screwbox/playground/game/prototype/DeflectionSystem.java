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

import static dev.screwbox.core.environment.Order.SIMULATION_PREPARE;

@ExecutionOrder(SIMULATION_PREPARE)
public class DeflectionSystem implements EntitySystem {
    private static final Archetype PHYSICS = Archetype.ofSpacial(DeflectionComponent.class, PhysicsComponent.class);
    private static final Archetype COLLIDERS = Archetype.ofSpacial(ColliderComponent.class);

    public void update(final Engine engine) {
        final var colliderEntities = engine.environment().fetchAll(COLLIDERS);
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        for (final var physicsEntity : physicsEntities) {
            var physics = physicsEntity.get(PhysicsComponent.class);
            final var bounds = physicsEntity.bounds();

            if (physics.velocity.x() > 0) {
                deflect(engine, physicsEntity, bounds.topRight(), bounds.bottomRight(), true);
            } else if (physics.velocity.x() < 0) {
                deflect(engine, physicsEntity, bounds.origin(), bounds.bottomLeft(), true);
            }

            if (physics.velocity.y() > 0) {
                deflect(engine, physicsEntity, bounds.bottomLeft(), bounds.bottomRight(), false);
            } else if (physics.velocity.y() < 0) {
                deflect(engine, physicsEntity, bounds.origin(), bounds.topRight(), false);
            }
        }
    }

    private static void deflect(
        Engine engine,
        Entity entity,
        Vector cornerA,
        Vector cornerB,
        boolean isHorizontal
    ) {
        Nudge result = getResult(engine, entity, cornerA, cornerB, isHorizontal);
        if (result == null) {
            return;
        }

        final var deflection = entity.get(DeflectionComponent.class);
        if (Math.abs(result.overlap()) > deflection.graceDistance) {
            return;
        }

        Vector checkOrigin = isHorizontal ? result.checkCorner().addY(result.overlap()) : result.checkCorner().addX(result.overlap());

        boolean isFree = engine.navigation().raycastFrom(checkOrigin)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(result.cast())
            .noHit();

        if (isFree) {
            double magnitude = deflection.graceSpeed * engine.loop().delta();
            entity.moveBy(result.nudgeDir().multiply(magnitude));
        }
    }

    private static Nudge getResult(Engine engine, Entity entity, Vector cornerA, Vector cornerB, boolean isHorizontal) {
        final var physics = entity.get(PhysicsComponent.class);
        final var cast = physics.velocity.multiply(engine.loop().delta());
        final var bounds = entity.bounds();

        var hitA = engine.navigation().raycastFrom(cornerA)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .selectAnyEntity();

        var hitB = engine.navigation().raycastFrom(cornerB)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .selectAnyEntity();

        if (hitA.isPresent() && hitB.isEmpty()) {
            Vector nudgeDir = isHorizontal ? Vector.y(1) : Vector.x(1);
            Bounds hitBounds = hitA.get().bounds();
            Vector checkCorner = cornerB;
            var overlap = isHorizontal ? hitBounds.maxY() - bounds.minY()
                : hitBounds.maxX() - bounds.minX();
            return new Nudge(cast, nudgeDir, checkCorner, overlap);
        }
        if (hitB.isPresent() && hitA.isEmpty()) {
            var nudgeDir = isHorizontal ? Vector.y(-1) : Vector.x(-1);
            Bounds hitBounds = hitB.get().bounds();
            var checkCorner = cornerA;
            var overlap = isHorizontal
                ? hitBounds.minY() - bounds.maxY()
                : hitBounds.minX() - bounds.maxX();
            return new Nudge(cast, nudgeDir, checkCorner, overlap);
        }
        return null;
    }

    private record Nudge(Vector cast, Vector nudgeDir, Vector checkCorner, double overlap) {
    }


    //TODO add ignoreingEntitiesNotInBounds for performance
    //TODO reduce checked borders for performance
}
