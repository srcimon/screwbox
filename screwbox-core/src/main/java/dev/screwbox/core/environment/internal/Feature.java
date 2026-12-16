package dev.screwbox.core.environment.internal;

import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ai.BoidSystem;
import dev.screwbox.core.environment.ai.ObjectivePathingSystem;
import dev.screwbox.core.environment.ai.PathMovementSystem;
import dev.screwbox.core.environment.ai.PatrolMovementSystem;
import dev.screwbox.core.environment.ai.TargetLockSystem;
import dev.screwbox.core.environment.ai.TargetMovementSystem;
import dev.screwbox.core.environment.audio.SoundSystem;
import dev.screwbox.core.environment.physics.CornerCorrectionSystem;
import dev.screwbox.core.environment.controls.JumpControlSystem;
import dev.screwbox.core.environment.controls.MovementControlSystem;
import dev.screwbox.core.environment.controls.SuspendJumpControlSystem;
import dev.screwbox.core.environment.fluids.DiveSystem;
import dev.screwbox.core.environment.fluids.FloatRotationSystem;
import dev.screwbox.core.environment.fluids.FloatSystem;
import dev.screwbox.core.environment.fluids.FluidEffectsSystem;
import dev.screwbox.core.environment.fluids.FluidInteractionSystem;
import dev.screwbox.core.environment.fluids.FluidPostProcessingSystem;
import dev.screwbox.core.environment.fluids.FluidRenderSystem;
import dev.screwbox.core.environment.fluids.FluidSystem;
import dev.screwbox.core.environment.fluids.FluidTurbulenceSystem;
import dev.screwbox.core.environment.light.LightRenderSystem;
import dev.screwbox.core.environment.logic.AreaTriggerSystem;
import dev.screwbox.core.environment.logic.StateSystem;
import dev.screwbox.core.environment.navigation.NavigationSystem;
import dev.screwbox.core.environment.particles.ParticleBurstSystem;
import dev.screwbox.core.environment.particles.ParticleEmitterSystem;
import dev.screwbox.core.environment.physics.AttachmentSystem;
import dev.screwbox.core.environment.physics.ChaoticMovementSystem;
import dev.screwbox.core.environment.physics.CollisionDetailsSystem;
import dev.screwbox.core.environment.physics.CollisionSensorSystem;
import dev.screwbox.core.environment.physics.CursorAttachmentSystem;
import dev.screwbox.core.environment.physics.GravitySystem;
import dev.screwbox.core.environment.physics.MagnetSystem;
import dev.screwbox.core.environment.physics.PhysicsSystem;
import dev.screwbox.core.environment.physics.TailwindSystem;
import dev.screwbox.core.environment.rendering.*;
import dev.screwbox.core.environment.smoke.SmokeRenderSystem;
import dev.screwbox.core.environment.smoke.WindForceSystem;
import dev.screwbox.core.environment.softphysics.*;
import dev.screwbox.core.environment.tweening.TweenDestroySystem;
import dev.screwbox.core.environment.tweening.TweenLightSystem;
import dev.screwbox.core.environment.tweening.TweenOpacitySystem;
import dev.screwbox.core.environment.tweening.TweenPositionSystem;
import dev.screwbox.core.environment.tweening.TweenScaleSystem;
import dev.screwbox.core.environment.tweening.TweenShaderSystem;
import dev.screwbox.core.environment.tweening.TweenSpinSystem;
import dev.screwbox.core.environment.tweening.TweenSystem;

import java.util.List;

public enum Feature {

    AI(
        new PatrolMovementSystem(),
        new PathMovementSystem(),
        new TargetLockSystem(),
        new BoidSystem(),
        new ObjectivePathingSystem(),
        new TargetMovementSystem()
    ),

    CONTROLS(
        new MovementControlSystem(),
        new JumpControlSystem(),
        new SuspendJumpControlSystem()
    ),

    TWEENING(
        new TweenSystem(),
        new TweenPositionSystem(),
        new TweenDestroySystem(),
        new TweenShaderSystem(),
        new TweenScaleSystem(),
        new TweenOpacitySystem(),
        new TweenSpinSystem(),
        new TweenLightSystem()
    ),

    RENDERING(
        new RenderUiSystem(),
        new AutoTileSystem(),
        new RenderNotificationsSystem(),
        new MotionRotationSystem(),
        new FixedRotationSystem(),
        new FlipSpriteSystem(),
        new FixedSpinSystem(),
        new RenderSystem(),
        new ReflectionRenderSystem(),
        new CameraLeadSystem(),
        new CameraSystem()
    ),

    LOGIC(
        new AreaTriggerSystem(),
        new StateSystem()
    ),

    FLUIDS(
        new FluidSystem(),
        new FluidPostProcessingSystem(),
        new FluidRenderSystem(),
        new FluidEffectsSystem(),
        new FloatRotationSystem(),
        new FluidInteractionSystem(),
        new DiveSystem(),
        new FluidTurbulenceSystem(),
        new FloatSystem()
    ),

    PHYSICS(
        new CollisionSensorSystem(),
        new AttachmentSystem(),
        new CollisionDetailsSystem(),
        new GravitySystem(),
        new CursorAttachmentSystem(),
        new MagnetSystem(),
        new PhysicsSystem(),
        new TailwindSystem(),
        new ChaoticMovementSystem(),
        new CornerCorrectionSystem()
    ),

    SOFT_PHYSICS(
        new SoftPhysicsSystem(),
        new SoftBodySystem(),
        new ClothRenderSystem(),
        new SoftBodyRenderSystem(),
        new SoftBodyCollisionSystem(),
        new SoftBodyBoundarySystem(),
        new SoftBodyShapeSystem(),
        new RopeOccluderSystem(),
        new SoftBodyOccluderSystem(),
        new SoftBodyPressureSystem(),
        new RopeRenderSystem(),
        new RopeSystem()
    ),

    NAVIGATION(
        new NavigationSystem()
    ),

    AUDIO(
        new SoundSystem()
    ),

    LIGHT(
        new LightRenderSystem()
    ),

    SMOKE(
        new SmokeRenderSystem(),
        new WindForceSystem()
    ),

    PARTICLES(
        new ParticleEmitterSystem(),
        new ParticleBurstSystem()
    );

    final List<EntitySystem> systems;

    Feature(final EntitySystem... systems) {
        this.systems = List.of(systems);
    }
}
