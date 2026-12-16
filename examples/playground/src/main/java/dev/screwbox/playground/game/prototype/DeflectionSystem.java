package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Time;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.navigation.Borders;

import static dev.screwbox.core.environment.Order.SIMULATION_PREPARE;

@ExecutionOrder(SIMULATION_PREPARE)
public class DeflectionSystem implements EntitySystem {
    private static final Archetype PHYSICS = Archetype.ofSpacial(DeflectionComponent.class, PhysicsComponent.class);
    private static final Archetype COLLIDERS = Archetype.ofSpacial(ColliderComponent.class);

    public void update(final Engine engine) {
        Time t = Time.now();
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        for (final var physicsEntity : physicsEntities) {
            var physics = physicsEntity.get(PhysicsComponent.class);
            final var bounds = physicsEntity.bounds();

            if (physics.velocity.x() > 0) {
                Vector cornerA = bounds.topRight();
                Nudge nudge = getResult(engine, physicsEntity, cornerA, bounds.bottomRight(), true);
                deflectNudge(engine, physicsEntity, true, nudge);
            } else if (physics.velocity.x() < 0) {
                Vector cornerB = bounds.bottomLeft();
                Nudge nudge = getResult(engine, physicsEntity, bounds.origin(), cornerB, true);
                deflectNudge(engine, physicsEntity, true, nudge);
            }

            if (physics.velocity.y() > 0) {
                Vector cornerA = bounds.bottomLeft();
                Nudge nudge = getResult(engine, physicsEntity, cornerA, bounds.bottomRight(), false);
                deflectNudge(engine, physicsEntity, false, nudge);
            } else if (physics.velocity.y() < 0) {
                Vector cornerB = bounds.topRight();
                Nudge nudge = getResult(engine, physicsEntity, bounds.origin(), cornerB, false);
                deflectNudge(engine, physicsEntity, false, nudge);
            }
        }
        System.out.println(Duration.since(t).nanos());
    }

    private static void deflectNudge(Engine engine, Entity entity, boolean isHorizontal, Nudge nudge) {
        if (nudge == null) {
            return;
        }

        final var deflection = entity.get(DeflectionComponent.class);
        if (Math.abs(nudge.overlap()) > deflection.graceDistance) {
            return;
        }

        Vector checkOrigin = isHorizontal ? nudge.checkCorner().addY(nudge.overlap()) : nudge.checkCorner().addX(nudge.overlap());

        boolean isFree = engine.navigation().raycastFrom(checkOrigin)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(nudge.cast())
            .noHit();

        if (isFree) {
            double magnitude = deflection.graceSpeed * engine.loop().delta();
            entity.moveBy(nudge.direction().multiply(magnitude));
        }
    }

    private static Nudge getResult(Engine engine, Entity entity, Vector cornerA, Vector checkCorner, boolean isHorizontal) {
        final var physics = entity.get(PhysicsComponent.class);
        final var cast = physics.velocity.multiply(engine.loop().delta());
        final var bounds = entity.bounds();

        var hitA = engine.navigation().raycastFrom(cornerA)
            .checkingFor(COLLIDERS)
//            .checkingBorders(isHorizontal ? Borders.VERTICAL : Borders.HORIZONTAL)
            .ignoringEntities(entity)
            .casting(cast)
            .selectAnyEntity();

        var hitB = engine.navigation().raycastFrom(checkCorner)
            .checkingFor(COLLIDERS)
//            .checkingBorders(isHorizontal ? Borders.VERTICAL : Borders.HORIZONTAL)
            .ignoringEntities(entity)
            .casting(cast)
            .selectAnyEntity();

        if (hitA.isPresent() && hitB.isEmpty()) {
            final var nudgeDir = isHorizontal 
                ? Vector.y(1)
                : Vector.x(1);
            final var hitBounds = hitA.get().bounds();
            final var overlap = isHorizontal
                ? hitBounds.maxY() - bounds.minY()
                : hitBounds.maxX() - bounds.minX();
            return new Nudge(cast, nudgeDir, checkCorner, overlap);
        }
        if (hitB.isPresent() && hitA.isEmpty()) {
            final var nudgeDir = isHorizontal 
                ? Vector.y(-1) 
                : Vector.x(-1);
            final  var hitBounds = hitB.get().bounds();
            final var overlap = isHorizontal
                ? hitBounds.minY() - bounds.maxY()
                : hitBounds.minX() - bounds.maxX();
            return new Nudge(cast, nudgeDir, cornerA, overlap);
        }
        return null;
    }

    private record Nudge(Vector cast, Vector direction, Vector checkCorner, double overlap) {

    }


    //TODO add ignoreingEntitiesNotInBounds for performance
    //TODO reduce checked borders for performance
}
