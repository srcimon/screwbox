package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Line;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Order;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.options.LineDrawOptions;
import dev.screwbox.core.graphics.options.RectangleDrawOptions;

import java.util.ArrayList;
import java.util.List;

public class DeflectionSystem implements EntitySystem {
    private static final Archetype PHYSICS = Archetype.ofSpacial(DeflectionComponent.class, PhysicsComponent.class);
    private static final Archetype COLLIDERS = Archetype.ofSpacial(ColliderComponent.class);

    static double graceDistance =8;
    @Override
    public void update(Engine engine) {

        final var colliderEntities = engine.environment().fetchAll(COLLIDERS);
        final var physicsEntities = engine.environment().fetchAll(PHYSICS);
        visualizePhysicsAndColliders(engine, colliderEntities, physicsEntities);


        for (final var physicsEntity : physicsEntities) {
            final List<Line> deflectorLines = new ArrayList<>();
            addHorizontalDeflectorLines(physicsEntity, colliderEntities, deflectorLines);
            var physics = physicsEntity.get(PhysicsComponent.class);
            if (physics.velocity.x() > 0) {
                for (final var deflectorLine : deflectorLines) {
                    visualizeLine(engine, deflectorLine, Color.BLUE);
                }
                boolean isBlockedOnTop = engine.navigation().raycastFrom(physicsEntity.bounds().topRight())
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .castingHorizontal(physics.velocity.x() * engine.loop().delta())
                    .hasHit();

                boolean isBlockedOnBottom = engine.navigation().raycastFrom(physicsEntity.bounds().bottomRight())
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .castingHorizontal(physics.velocity.x() * engine.loop().delta())
                    .hasHit();

                boolean isBlockedOnTopGraceDistance = engine.navigation().raycastFrom(physicsEntity.bounds().topRight().addY(-graceDistance))
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .castingHorizontal(physics.velocity.x() * engine.loop().delta())
                    .hasHit();

                boolean isBlockedOnBottomGraceDistance = engine.navigation().raycastFrom(physicsEntity.bounds().bottomRight().addY(graceDistance))
                    .checkingFor(Archetype.ofSpacial(ColliderComponent.class))
                    .castingHorizontal(physics.velocity.x() * engine.loop().delta())
                    .hasHit();

                if(isBlockedOnTop && !isBlockedOnBottom) {
                    if(!isBlockedOnBottomGraceDistance) {
                        physicsEntity.moveBy(Vector.y(graceDistance*engine.loop().delta()*11));
                    }
                }
                if(!isBlockedOnTop && isBlockedOnBottom) {
                    if(!isBlockedOnTopGraceDistance) {
                        physicsEntity.moveBy(Vector.y(graceDistance*engine.loop().delta()*-11));
                    }
                }
            }

        }

    }

    private static void addHorizontalDeflectorLines(Entity physicsEntity, List<Entity> colliderEntities, List<Line> deflectorLines) {
        var test = physicsEntity.bounds().expand(1);
        for (final var collider : colliderEntities) {
            Bounds colliderBounds = collider.bounds();
            if (colliderBounds.intersects(test)) {
                deflectorLines.add(Line.between(colliderBounds.origin(), colliderBounds.bottomLeft()));
                deflectorLines.add(Line.between(colliderBounds.topRight(), colliderBounds.bottomRight()));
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
