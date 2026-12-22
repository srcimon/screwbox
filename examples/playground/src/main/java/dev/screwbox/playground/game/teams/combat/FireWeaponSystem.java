package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Bounds;
import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.Vector;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.audio.Sound;
import dev.screwbox.core.audio.SoundBundle;
import dev.screwbox.core.audio.SoundOptions;
import dev.screwbox.core.audio.Synthesizer;
import dev.screwbox.core.audio.Voice;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.Order;
import dev.screwbox.core.environment.core.TransformComponent;
import dev.screwbox.core.environment.light.GlowComponent;
import dev.screwbox.core.environment.light.PointLightComponent;
import dev.screwbox.core.environment.light.SpotLightComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Shader;
import dev.screwbox.core.graphics.ShaderSetup;
import dev.screwbox.core.graphics.internal.ImageOperations;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.playground.game.teams.PlayerComponent;

import java.awt.*;
import java.awt.image.BufferedImage;

@ExecutionOrder(Order.SIMULATION_LATE)
public class FireWeaponSystem implements EntitySystem {

    private static final Archetype FIREING = Archetype.ofSpacial(AttackIntentComponent.class, PlayerComponent.class, EquippedWeaponComponent.class);
private static final Asset<Sound> HANDGUN = Sound.assetFromFile("sounds/handgun.wav");
private static final Asset<Sound> DISSOLVE = Sound.assetFromFile("sounds/dissolve.wav");
    //TODO new feature
    static class RotationShader extends Shader {

        protected RotationShader() {
            super("RotationShader");
        }

        @Override
        public BufferedImage apply(BufferedImage source, Percent progress) {
            var clone = ImageOperations.createEmptyImageOfSameSize(source);
            var g2d = clone.createGraphics();
            // 1. Draw the original image as the base layer

            // Optional: Enable anti-aliasing for smooth rotated edges
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            // 2. Calculate rotation angle (e.g., 0 to 360 degrees based on progress)
            double angleInRadians = Math.toRadians(360.0 * progress.value()); // Adjust method to match your Percent API

            // 3. Rotate around the center of the image (or your overlay's center)
            int centerX = clone.getWidth() / 2;
            int centerY = clone.getHeight() / 2;
            g2d.rotate(angleInRadians, centerX, centerY);

            // 4. Draw your rotated graphics here (e.g., another BufferedImage or shapes)
            // Example drawing an overlay image centered:
             int x = centerX - (source.getWidth() / 2);
             int y = centerY - (source.getHeight() / 2);
                 g2d.drawImage(source, x, y, null);

            // Example drawing a rotated shape:
            return clone;
        }
    }
    @Override
    public void update(Engine engine) {
        for (final var fireringEntity : engine.environment().fetchAll(FIREING)) {
            final var intent = fireringEntity.get(AttackIntentComponent.class);
            final var velocity = intent.direction.length(180);
            final var weapon = fireringEntity.get(EquippedWeaponComponent.class);
            final Vector origin = weapon.direction.addDegrees(-90)
                .rotateAroundCenter(fireringEntity.position(), fireringEntity.position().addX(weapon.length));

            engine.audio().playSound(HANDGUN, SoundOptions.playOnce().position(fireringEntity.position()).randomness(0.02));
            engine.environment().addEntity(new Entity(engine.environment().allocateId())
                .add(new ShotComponent(), shot -> {
                    shot.teamId = fireringEntity.get(PlayerComponent.class).teamId;
                    shot.dissolveSound=DISSOLVE;
                })
                .add(new SpotLightComponent(20, Color.WHITE.opacity(0.25)))
                .add(new GlowComponent(10, Color.BLUE.opacity(0.2)), glow -> glow.lensFlare = null)
                .add(new RenderComponent(weapon.shot, SpriteDrawOptions.originalSize()
                    .drawOrder(weapon.drawOrder)
                    .shaderSetup(ShaderSetup.shader(new RotationShader()).progress(Percent.of((weapon.direction.degrees() / 360)).addWithOverflow(-0.25)))//TODO Angle.percent()
                    ))
                .add(new PhysicsComponent(velocity), p -> p.ignoreCollisions = true)
                .add(new TransformComponent(Bounds.atPosition(origin, 4, 4)))
            );
            fireringEntity.remove(AttackIntentComponent.class);
            weapon.isReady = false;
            weapon.amuniation--;
            weapon.reloadScheduler.restart(engine.loop().time());
        }
    }
}
