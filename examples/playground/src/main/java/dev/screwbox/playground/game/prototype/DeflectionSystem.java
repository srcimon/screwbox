package dev.screwbox.playground.game.prototype;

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

            if (physics.velocity.x() != 0) {
                final boolean movingRight = physics.velocity.x() > 0;
                final var cornerA = movingRight ? bounds.topRight() : bounds.origin();
                final var cornerB = movingRight ? bounds.bottomRight() : bounds.bottomLeft();
                deflect(engine, physicsEntity, cornerA, cornerB, Vector.y(1));
            }

            if (physics.velocity.y() != 0) {
                final boolean movingDown = physics.velocity.y() > 0;
                final var cornerA = movingDown ? bounds.bottomLeft() : bounds.origin();
                final var cornerB = movingDown ? bounds.bottomRight() : bounds.topRight();
                deflect(engine, physicsEntity, cornerA, cornerB, Vector.x(1));
            }
        }
    }

    private static void deflect(
        Engine engine,
        Entity entity,
        Vector cornerA,
        Vector cornerB,
        Vector baseNudgeDir
    ) {
        final var physics = entity.get(PhysicsComponent.class);
        final var cast = physics.velocity.multiply(engine.loop().delta());
        final var deflection = entity.get(DeflectionComponent.class);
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

        if ((hitA.isPresent() && hitB.isPresent()) || (hitA.isEmpty() && hitB.isEmpty())) {
            return;
        }

        // Determine which corner is hit and the corresponding nudge direction
        Vector nudgeDir;
        Entity hitEntity;
        Vector checkCorner;
        double overlap;

        if (hitA.isPresent()) {
            nudgeDir = baseNudgeDir;
            hitEntity = hitA.get();
            checkCorner = cornerB;
            if (nudgeDir.y() != 0) {
                overlap = hitEntity.bounds().maxY() - bounds.minY();
            } else {
                overlap = hitEntity.bounds().maxX() - bounds.minX();
            }
        } else {
            nudgeDir = baseNudgeDir.multiply(-1);
            hitEntity = hitB.get();
            checkCorner = cornerA;
            if (nudgeDir.y() != 0) {
                overlap = hitEntity.bounds().minY() - bounds.maxY();
            } else {
                overlap = hitEntity.bounds().minX() - bounds.maxX();
            }
        }

        boolean isMovingIntoWall = physics.velocity.dotProduct(nudgeDir) < 0;
        if (isMovingIntoWall || Math.abs(overlap) > deflection.graceDistance) {
            return;
        }

        // Check if the space in the nudge direction is actually clear
        Vector checkOrigin = nudgeDir.y() != 0 ? checkCorner.addY(overlap) : checkCorner.addX(overlap);

        boolean isFree = engine.navigation().raycastFrom(checkOrigin)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .noHit();

        if (isFree) {
            double magnitude = deflection.graceSpeed * engine.loop().delta();
            entity.moveBy(nudgeDir.multiply(magnitude));
        }
    }


    //TODO add ignoreingEntitiesNotInBounds for performance
    //TODO reduce checked borders for performance
}
