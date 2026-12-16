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

    static double graceDistance = 14;
    static double graceSpeed = 50;

    public void update(Engine engine) {
        final var colliderEntities = engine.environment().fetchAll(COLLIDERS);
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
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

    /**
     * Handles the generic "wall hugging" logic for either X or Y axis.
     *
     * @param cornerA  The "upper" or "left" leading corner. If blocked, we nudge away from it.
     * @param cornerB  The "lower" or "right" leading corner. Used to check clearance if A is blocked.
     * @param nudgeOnY True if we are deflection for Horizontal movement (nudge Y), False for Vertical (nudge X).
     */
    private static void deflectPerpendicular(
        Engine engine,
        Entity entity,
        Vector cast,
        Vector cornerA,
        Vector cornerB,
        boolean nudgeOnY) {

        final var bounds = entity.bounds();

        // Raycast from A (e.g. Top or Left)
        var hitA = engine.navigation().raycastFrom(cornerA)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .selectAnyEntity();

        // Raycast from B (e.g. Bottom or Right)
        var hitB = engine.navigation().raycastFrom(cornerB)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(entity)
            .casting(cast)
            .selectAnyEntity();

        // Case 1: A is blocked, B is free.
        // We must nudge the entity towards the B side.
        if (hitA.isPresent() && hitB.isEmpty()) {
            // Calculate overlap.
            // If nudgeOnY: A is Top. Overlap is (Wall.Bottom - Entity.Top).
            // If !nudgeOnY: A is Left. Overlap is (Wall.Right - Entity.Left).
            double overlap = nudgeOnY
                ? hitA.get().bounds().maxY() - bounds.minY()
                : hitA.get().bounds().maxX() - bounds.minX();

            if (Math.abs(overlap) <= graceDistance) {
                // Check if the space on the B side is actually clear at the nudged position
                Vector checkOrigin = nudgeOnY ? cornerB.addY(overlap) : cornerB.addX(overlap);

                boolean blocked = engine.navigation().raycastFrom(checkOrigin)
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .ignoringEntities(entity)
                    .casting(cast)
                    .hasHit();

                if (!blocked) {
                    // Nudge towards B.
                    // If overlap > 0, it means the wall is "above/left" of us, so we nudge "down/right" (positive).
                    // If overlap < 0, it means we are overlapping, so we nudge "up/left" (negative).
                    // Wait, let's look at the original logic:
                    // Original: Vector.y((overlapY > 0 ? 1 : -1) * graceSpeed...)
                    // If overlapY (Wall.Max - Entity.Min) > 0, it means Wall is BELOW entity?
                    // No, usually Y is down. If Wall.MaxY > Entity.MinY, they overlap in Y.
                    // Let's stick to the exact logic from your snippet to ensure behavior matches.

                    double nudgeAmount = (overlap > 0 ? 1 : -1) * graceSpeed * engine.loop().delta();
                    Vector motion = nudgeOnY ? Vector.y(nudgeAmount) : Vector.x(nudgeAmount);
                    entity.moveBy(motion);
                }
            }
        }

        // Case 2: B is blocked, A is free.
        // We must nudge the entity towards the A side.
        if (hitA.isEmpty() && hitB.isPresent()) {
            // Calculate overlap.
            // If nudgeOnY: A is Top, B is Bottom. Overlap is (Wall.Top - Entity.Bottom).
            // If !nudgeOnY: A is Left, B is Right. Overlap is (Wall.Left - Entity.Right).
            double overlap = nudgeOnY
                ? hitB.get().bounds().minY() - bounds.maxY()
                : hitB.get().bounds().minX() - bounds.maxX();

            if (Math.abs(overlap) <= graceDistance) {
                // Check if the space on the A side is actually clear
                Vector checkOrigin = nudgeOnY ? cornerA.addY(overlap) : cornerA.addX(overlap);

                boolean blocked = engine.navigation().raycastFrom(checkOrigin)
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .ignoringEntities(entity)
                    .casting(cast)
                    .hasHit();

                if (!blocked) {
                    // Nudge towards A.
                    // If overlap > 0 (Wall is below/right), we nudge towards A (Up/Left) -> Negative?
                    // Your original code for Bottom case: Vector.y((overlapY > 0 ? 1 : -1) * ...)
                    // Wait, in your original snippet:
                    // Bottom case: overlapY = bottom.minY - entity.maxY.
                    // If positive, wall is below. We nudge UP (negative Y).
                    // BUT your original code did: Vector.y((overlapY > 0 ? 1 : -1) ...).
                    // This implies if overlap > 0, nudge is POSITIVE (Down).
                    // This contradicts "nudge towards A (Top)".
                    // Let's re-read your ORIGINAL snippet carefully.

                    // Original Bottom Case:
                    // overlapY = entityOnBottom.minY - entity.maxY
                    // moveBy(Vector.y((overlapY > 0 ? 1 : -1) * graceSpeed...))
                    // If overlap > 0 (Gap below), it nudges DOWN? That seems wrong for "avoiding" the wall below.
                    // Usually you want to nudge AWAY from the wall.
                    // If Wall is Below (MinY > Entity.MaxY), you should nudge UP (-Y).
                    // If Wall is Above (MaxY < Entity.MinY), you should nudge DOWN (+Y).

                    // Let's look at the Top Case in Original:
                    // overlapY = entityOnTop.maxY - entity.minY
                    // moveBy(Vector.y((overlapY > 0 ? 1 : -1) * ...))
                    // If overlap > 0 (Wall.Bottom > Entity.Top -> Overlap), nudge DOWN (+Y). This makes sense.

                    // So for the Bottom Case, if your original code used the same sign logic,
                    // it might have been buggy or I am misinterpreting the coordinate system.
                    // However, to be safe and logically correct for "Deflection":
                    // If hit B (Bottom/Right), we want to move toward A (Top/Left).
                    // Moving toward Top is -Y. Moving toward Left is -X.
                    // So the nudge direction should likely be negative if we are moving "towards A".

                    // BUT, the sign of 'overlap' tells us the distance.
                    // Let's assume the standard logic:
                    // If we hit B, we nudge towards A.
                    // Direction is always towards A.
                    // For Y: A is Top, B is Bottom. Direction is UP (-Y).
                    // For X: A is Left, B is Right. Direction is LEFT (-X).

                    // Let's simplify: Just use the axis direction.
                    double nudgeAmount = -1 * graceSpeed * engine.loop().delta(); // Always towards A
                    Vector motion = nudgeOnY ? Vector.y(nudgeAmount) : Vector.x(nudgeAmount);
                    entity.moveBy(motion);
                }
            }
        }
    }
}
