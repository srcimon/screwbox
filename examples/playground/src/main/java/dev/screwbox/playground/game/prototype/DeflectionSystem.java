package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Line;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.Order;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.options.LineDrawOptions;
import dev.screwbox.core.graphics.options.RectangleDrawOptions;

import java.util.List;

import static dev.screwbox.core.environment.Order.SIMULATION_PREPARE;

@ExecutionOrder(SIMULATION_PREPARE)
public class DeflectionSystem implements EntitySystem {
    private static final Archetype PHYSICS = Archetype.ofSpacial(DeflectionComponent.class, PhysicsComponent.class);
    private static final Archetype COLLIDERS = Archetype.ofSpacial(ColliderComponent.class);

    public void update(Engine engine) {
        final var colliderEntities = engine.environment().fetchAll(COLLIDERS);
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        visualizePhysicsAndColliders(engine, colliderEntities, physicsEntities);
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
            // A is hit. Nudge towards B.
            // baseNudgeDir is the direction towards B (e.g. Down or Right)
            nudgeDir = baseNudgeDir;
            hitEntity = hitA.get();
            checkCorner = cornerB;

            // Calculate overlap relative to the hit corner's side
            // If Y nudge: A is Top. Overlap = Wall.Bottom - Entity.Top
            // If X nudge: A is Left. Overlap = Wall.Right - Entity.Left
            // We can derive this from the axis of baseNudgeDir
            if (nudgeDir.y() != 0) {
                overlap = hitEntity.bounds().maxY() - bounds.minY();
            } else {
                overlap = hitEntity.bounds().maxX() - bounds.minX();
            }
        } else {
            // B is hit. Nudge towards A.
            // Direction is opposite of baseNudgeDir (e.g. Up or Left)
            nudgeDir = baseNudgeDir.multiply(-1);
            hitEntity = hitB.get();
            checkCorner = cornerA;

            // Calculate overlap relative to the hit corner's side
            // If Y nudge: B is Bottom. Overlap = Wall.Top - Entity.Bottom
            // If X nudge: B is Right. Overlap = Wall.Left - Entity.Right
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

        boolean blocked = engine.navigation().raycastFrom(checkOrigin)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .hasHit();

        if (!blocked) {
            double magnitude = deflection.graceSpeed * engine.loop().delta();
            entity.moveBy(nudgeDir.multiply(magnitude));
        }
    }

    private static void visualizePhysicsAndColliders(Engine engine, List<Entity> colliderEntities, List<Entity> physicsEntities) {
        colliderEntities.forEach(collider -> {
            engine.graphics().world().drawRectangle(collider.bounds(), RectangleDrawOptions.outline(Color.YELLOW).strokeWidth(0.25).drawOrder(Order.DEBUG_OVERLAY_LATE.drawOrder()));
            engine.graphics().world().drawLine(collider.bounds().origin(), collider.bounds().bottomRight(), LineDrawOptions.color(Color.YELLOW).strokeWidth(0.25).drawOrder(Order.DEBUG_OVERLAY_LATE.drawOrder()));
        });

        physicsEntities.forEach(p -> {
            engine.graphics().world().drawRectangle(p.bounds(), RectangleDrawOptions.outline(Color.GREEN).strokeWidth(0.25).drawOrder(Order.DEBUG_OVERLAY_LATE.drawOrder()));
            var line = Line.between(p.bounds().origin(), p.bounds().bottomLeft());
            Color color = Color.GREEN;
            visualizeLine(engine, line, color);
            visualizeLine(engine, Line.between(p.position(), p.position().add(p.get(PhysicsComponent.class).velocity)), color);
        });
    }


    //TODO add ignoreingEntitiesNotInBounds for performance
    //TODO reduce checked borders for performance

    private static void visualizeLine(Engine engine, Line line, Color color) {
        engine.graphics().world().drawLine(line, LineDrawOptions.color(color).strokeWidth(0.25).drawOrder(Order.DEBUG_OVERLAY_LATE.drawOrder()));
    }
    //TODO engine.debug().hightlight(entity, Color.RED);
}
