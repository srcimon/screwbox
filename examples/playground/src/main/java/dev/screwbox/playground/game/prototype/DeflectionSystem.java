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

        if ((hitA.isPresent() && hitB.isPresent()) || (hitA.isEmpty() && hitB.isEmpty())) {
            return;
        }

        // Determine which corner is hit and the corresponding nudge direction
        Vector nudgeDir;
        Entity hitEntity;
        Vector checkCorner;
        double overlap;

        if (hitA.isPresent()) {
            nudgeDir = isHorizontal ? Vector.y(1) : Vector.x(1);
            hitEntity = hitA.get();
            checkCorner = cornerB;
            if (nudgeDir.y() != 0) {
                overlap = hitEntity.bounds().maxY() - bounds.minY();
            } else {
                overlap = hitEntity.bounds().maxX() - bounds.minX();
            }
        } else {
            nudgeDir = isHorizontal ? Vector.y(-1) : Vector.x(-1);
            hitEntity = hitB.get();
            checkCorner = cornerA;
            if (nudgeDir.y() != 0) {
                overlap = hitEntity.bounds().minY() - bounds.maxY();
            } else {
                overlap = hitEntity.bounds().minX() - bounds.maxX();
            }
        }

        final var deflection = entity.get(DeflectionComponent.class);
        if (Math.abs(overlap) > deflection.graceDistance) {
            return;
        }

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
