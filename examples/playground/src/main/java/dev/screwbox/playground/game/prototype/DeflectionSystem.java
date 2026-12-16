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
import dev.screwbox.core.navigation.Borders;

import java.util.List;

import static dev.screwbox.core.environment.Order.SIMULATION_PREPARE;

@ExecutionOrder(SIMULATION_PREPARE)
public class DeflectionSystem implements EntitySystem {
    private static final Archetype PHYSICS = Archetype.ofSpacial(DeflectionComponent.class, PhysicsComponent.class);
    private static final Archetype COLLIDERS = Archetype.ofSpacial(ColliderComponent.class);

    static double graceDistance = 8;
    static double graceSpeed = 50;

    public void update(Engine engine) {

        final var colliderEntities = engine.environment().fetchAll(COLLIDERS);
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        visualizePhysicsAndColliders(engine, colliderEntities, physicsEntities);

        for (final var physicsEntity : physicsEntities) {
            var physics = physicsEntity.get(PhysicsComponent.class);
            if (physics.velocity.x() > 0) {
                processMotion(engine, physicsEntity, physics, true);
            } else if (physics.velocity.x() < 0) {
                processMotion(engine, physicsEntity, physics, false);
            }
        }
    }


    private static void processMotion(Engine engine, Entity physicsEntity, PhysicsComponent physics, boolean movingRight) {
        double castDist = physics.velocity.x() * engine.loop().delta();
        var topCorner = movingRight ? physicsEntity.bounds().topRight() : physicsEntity.bounds().origin();
        var bottomCorner = movingRight ? physicsEntity.bounds().bottomRight() : physicsEntity.bounds().bottomLeft();

        var entityOnTop = engine.navigation().raycastFrom(topCorner)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(physicsEntity)
            .checkingBorders(Borders.VERTICAL)
            .castingHorizontal(castDist)
            .selectAnyEntity();

        var entityOnBottom = engine.navigation().raycastFrom(bottomCorner)
            .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
            .ignoringEntities(physicsEntity)
            .checkingBorders(Borders.VERTICAL)
            .castingHorizontal(castDist)
            .selectAnyEntity();

        if (entityOnTop.isPresent() && entityOnBottom.isEmpty()) {
            var overlapY = entityOnTop.get().bounds().maxY() - physicsEntity.bounds().minY();
            if (Math.abs(overlapY) <= graceDistance) {
                var checkOrigin = bottomCorner.addY(overlapY);
                boolean blocked = engine.navigation().raycastFrom(checkOrigin)
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .ignoringEntities(physicsEntity)
                    .checkingBorders(Borders.VERTICAL)
                    .castingHorizontal(castDist)
                    .hasHit();

                if (!blocked) {
                    physicsEntity.moveBy(Vector.y(graceSpeed * engine.loop().delta()));
                }
            }
        }

        if (entityOnTop.isEmpty() && entityOnBottom.isPresent()) {
            var overlapY = entityOnBottom.get().bounds().minY() - physicsEntity.bounds().maxY();
            if (Math.abs(overlapY) <= graceDistance) {
                var checkOrigin = topCorner.addY(overlapY);
                boolean blocked = engine.navigation().raycastFrom(checkOrigin)
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .ignoringEntities(physicsEntity)
                    .checkingBorders(Borders.VERTICAL)
                    .castingHorizontal(castDist)
                    .hasHit();

                if (!blocked) {
                    physicsEntity.moveBy(Vector.y(-graceSpeed * engine.loop().delta()));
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



    private static void visualizeLine(Engine engine, Line line, Color color) {
        engine.graphics().world().drawLine(line, LineDrawOptions.color(color).strokeWidth(0.25).drawOrder(Order.DEBUG_OVERLAY_LATE.drawOrder()));
    }
    //TODO engine.debug().hightlight(entity, Color.RED);
}
