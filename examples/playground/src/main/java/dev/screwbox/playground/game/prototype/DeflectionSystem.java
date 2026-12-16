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
        final var vel = physics.velocity;

        // 1. Horizontal Deflection (Nudge Y)
        if (vel.x() != 0) {
            boolean movingRight = vel.x() > 0;
            // If moving right, the "front" is the Right side.
            // Corner A (Top-Right) and Corner B (Bottom-Right) are the leading corners.
            var cornerA = movingRight ? bounds.topRight() : bounds.origin();
            var cornerB = movingRight ? bounds.bottomRight() : bounds.bottomLeft();

            // Nudge direction is perpendicular to movement.
            // If moving Right/Left, the perpendicular axis is Y.
            // We want to nudge "away" from the hit corner.
            // But actually, we just need to know the Y-direction of the nudge.
            // Let's pass the explicit nudge direction to the helper.

            // If moving Right:
            //   Hit Top (A) -> Nudge Down (+Y)
            //   Hit Bottom (B) -> Nudge Up (-Y)

            // If Moving Left:
            //   Hit Top (A) -> Nudge Down (+Y)
            //   Hit Bottom (B) -> Nudge Up (-Y)

            // So for Horizontal movement, the Y-nudge direction depends on which corner hit,
            // but NOT on Left vs Right.
            // Wait, if moving Left, A is TopLeft, B is BottomLeft.
            // Hit TopLeft -> Nudge Down.
            // Hit BottomLeft -> Nudge Up.

            // So we can just pass a "Y nudge base direction" of 1 (Down) for Case A, -1 (Up) for Case B?
            // No, let's stick to the Vector approach.

            deflect(engine, physicsEntity, cast, cornerA, cornerB, Vector.y(1)); // Base nudge for A is Down?
            // Actually, it's easier to just let the helper figure it out based on the hit.
        }

        // 2. Vertical Deflection (Nudge X)
        if (vel.y() != 0) {
            boolean movingDown = vel.y() > 0;
            var cornerA = movingDown ? bounds.bottomLeft() : bounds.origin();
            var cornerB = movingDown ? bounds.bottomRight() : bounds.topRight();

            // Similar logic.
            deflect(engine, physicsEntity, cast, cornerA, cornerB, Vector.x(1)); // Base nudge for A?
        }
    }


    private static void deflect(
        Engine engine,
        Entity entity,
        Vector cast,
        Vector cornerA,
        Vector cornerB,
        Vector baseNudgeDir // Direction to nudge if A is hit
    ) {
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

        // We only act if exactly one corner is blocked
        if (hitA.isPresent() && hitB.isPresent()) return;
        if (hitA.isEmpty() && hitB.isEmpty()) return;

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

        // Check player intent: Are they moving into the wall?
        // If dot product is negative, they are moving opposite to nudgeDir (into the wall).
        boolean isMovingIntoWall = physics.velocity.dotProduct(nudgeDir) < 0;
        if (isMovingIntoWall) return;

        // Check if overlap is small enough to "nudge" rather than "block"
        if (Math.abs(overlap) > graceDistance) return;

        // Check if the space in the nudge direction is actually clear
        Vector checkOrigin = nudgeDir.y() != 0 ? checkCorner.addY(overlap) : checkCorner.addX(overlap);

        boolean blocked = engine.navigation().raycastFrom(checkOrigin)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .hasHit();

        if (!blocked) {
            double magnitude = graceSpeed * engine.loop().delta();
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
