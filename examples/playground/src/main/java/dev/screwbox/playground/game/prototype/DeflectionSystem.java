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

    static double graceDistance = 14;
    static double graceSpeed = 50;

    public void update(Engine engine) {
        final var colliderEntities = engine.environment().fetchAll(COLLIDERS);
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        visualizePhysicsAndColliders(engine, colliderEntities, physicsEntities);
        for (final var physicsEntity : physicsEntities) {
            var physics = physicsEntity.get(PhysicsComponent.class);
            if (!physics.velocity.isZero()) {
                processMotion(engine, physicsEntity, physics);

            }
        }
    }


    private static void processMotion(Engine engine, Entity physicsEntity, PhysicsComponent physics) {
        final var cast = physics.velocity.multiply(engine.loop().delta());
        final var bounds = physicsEntity.bounds();

        // 1. Horizontal Deflection (Nudge vertically)
        if (physics.velocity.x() != 0) {
            boolean movingRight = physics.velocity.x() > 0;

            // Leading corners based on direction
            var cornerTop = movingRight ? bounds.topRight() : bounds.origin();
            var cornerBottom = movingRight ? bounds.bottomRight() : bounds.bottomLeft();

            // When a wall is hit on 'Top', we check clearance from 'Bottom' and nudge 'Down'
            // When a wall is hit on 'Bottom', we check clearance from 'Top' and nudge 'Up'
            deflectPerpendicular(engine, physicsEntity, cast, cornerTop, cornerBottom, true);
        }

        // 2. Vertical Deflection (Nudge horizontally)
        if (physics.velocity.y() != 0) {
            boolean movingDown = physics.velocity.y() > 0;

            // Leading corners based on direction
            var cornerLeft = movingDown ? bounds.bottomLeft() : bounds.origin();
            var cornerRight = movingDown ? bounds.bottomRight() : bounds.topRight();

            // When a wall is hit on 'Left', we check clearance from 'Right' and nudge 'Right'
            // When a wall is hit on 'Right', we check clearance from 'Left' and nudge 'Left'
            deflectPerpendicular(engine, physicsEntity, cast, cornerLeft, cornerRight, false);
        }
    }


    private static void deflectPerpendicular(
        Engine engine,
        Entity entity,
        Vector cast,
        Vector cornerA,
        Vector cornerB,
        boolean nudgeOnY) {

        final var physics = entity.get(PhysicsComponent.class);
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

        // --- CASE 1: Corner A is blocked ---
        if (hitA.isPresent() && hitB.isEmpty()) {
            // We want to nudge TOWARDS B.
            // If nudgeOnY: A is Top, B is Bottom. Towards B is DOWN (+Y).
            // If !nudgeOnY: A is Left, B is Right. Towards B is RIGHT (+X).
            Vector nudgeDir = nudgeOnY ? Vector.y(1) : Vector.x(1);

            // Check Intent: If player is moving AGAINST the nudge (Into the wall), skip.
            // Dot product < 0 means moving opposite to nudgeDir.
            boolean isMovingIntoWall = physics.velocity.dotProduct(nudgeDir) < 0;

            if (isMovingIntoWall) return;

            double overlap = nudgeOnY
                ? hitA.get().bounds().maxY() - bounds.minY()
                : hitA.get().bounds().maxX() - bounds.minX();

            if (Math.abs(overlap) <= graceDistance) {
                Vector checkOrigin = nudgeOnY ? cornerB.addY(overlap) : cornerB.addX(overlap);

                boolean blocked = engine.navigation().raycastFrom(checkOrigin)
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .ignoringEntities(entity)
                    .casting(cast)
                    .hasHit();

                if (!blocked) {
                    // FIX: Use the direction vector, scaled by speed
                    double magnitude = graceSpeed * engine.loop().delta();
                    Vector motion = nudgeDir.multiply(magnitude);
                    entity.moveBy(motion);
                }
            }
        }

        // --- CASE 2: Corner B is blocked ---
        if (hitA.isEmpty() && hitB.isPresent()) {
            // We want to nudge TOWARDS A.
            // If nudgeOnY: A is Top, B is Bottom. Towards A is UP (-Y).
            // If !nudgeOnY: A is Left, B is Right. Towards A is LEFT (-X).
            Vector nudgeDir = nudgeOnY ? Vector.y(-1) : Vector.x(-1);

            // Check Intent: If player is moving AGAINST the nudge (Into the wall B), skip.
            boolean isMovingIntoWall = physics.velocity.dotProduct(nudgeDir) < 0;

            if (isMovingIntoWall) return;

            double overlap = nudgeOnY
                ? hitB.get().bounds().minY() - bounds.maxY()
                : hitB.get().bounds().minX() - bounds.maxX();

            if (Math.abs(overlap) <= graceDistance) {
                Vector checkOrigin = nudgeOnY ? cornerA.addY(overlap) : cornerA.addX(overlap);

                boolean blocked = engine.navigation().raycastFrom(checkOrigin)
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .ignoringEntities(entity)
                    .casting(cast)
                    .hasHit();

                if (!blocked) {
                    // FIX: Use the direction vector (which is already negative for Up/Left)
                    double magnitude = graceSpeed * engine.loop().delta();
                    Vector motion = nudgeDir.multiply(magnitude);
                    entity.moveBy(motion);
                }
            }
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
