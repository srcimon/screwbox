package dev.screwbox.playground.game;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.audio.SoundBundle;
import dev.screwbox.core.audio.SoundOptions;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.core.TransformComponent;
import dev.screwbox.core.environment.light.GlowComponent;
import dev.screwbox.core.environment.light.PointLightComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.SpriteBundle;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.playground.game.teams.ai.ShotComponent;

public class GameFunctions {

    //TODO get rid of this
    public static void triggerShot(Engine engine, int teamId, Vector velocity, Vector position, int drawOrder) {
        engine.audio().playSound(SoundBundle.PHASER, SoundOptions.playOnce().position(position));
        engine.graphics().smoke().emit(Bounds.atPosition(position, 16, 16), velocity.multiply(2), 2, Color.RED);
        engine.environment().addEntity(new Entity(engine.environment().allocateId())
            .add(new ShotComponent(), shot -> shot.teamId = teamId)
            .add(new PointLightComponent(40, Color.RED.opacity(0.5)))
            .add(new GlowComponent(42, Color.RED.opacity(0.1)), glow -> glow.lensFlare = null)
            .add(new RenderComponent(SpriteBundle.DOT_YELLOW, SpriteDrawOptions.scaled(0.25).drawOrder(drawOrder)))
            .add(new PhysicsComponent(velocity), p -> p.ignoreCollisions = true)
            .add(new TransformComponent(Bounds.atPosition(position, 4, 4)))
        );
    }
}
