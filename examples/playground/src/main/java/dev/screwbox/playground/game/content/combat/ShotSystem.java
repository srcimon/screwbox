package dev.screwbox.playground.game.content.combat;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Duration;
import dev.screwbox.core.Ease;
import dev.screwbox.core.Engine;
import dev.screwbox.core.audio.SoundOptions;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.light.OrthographicWallComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.environment.tweening.TweenComponent;
import dev.screwbox.core.environment.tweening.TweenDestroyComponent;
import dev.screwbox.core.environment.tweening.TweenOpacityComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.Pixelperfect;
import dev.screwbox.playground.game.content.PlayerComponent;
import dev.screwbox.playground.game.content.health.DamageType;
import dev.screwbox.playground.game.content.health.HealthComponent;

public class ShotSystem implements EntitySystem {
    private static final Archetype SHOTS = Archetype.ofSpacial(ShotComponent.class);
    private static final Archetype TARGETS = Archetype.ofSpacial(PlayerComponent.class);
    private static final Archetype OBSTACLES = Archetype.ofSpacial(ShotObstacleComponent.class);


    @Override
    public void update(Engine engine) {
        final var shots = engine.environment().fetchAll(SHOTS);
        for (final var shot : shots) {
            ShotComponent shotComponent = shot.get(ShotComponent.class);
            var invulnerableTeam = shotComponent.teamId;
            for (final var target : engine.environment().fetchAll(TARGETS)) {
                if (shot.intersects(target) && target.get(PlayerComponent.class).teamId != invulnerableTeam) {
                    var healthComponent = target.get(HealthComponent.class);
                    healthComponent.health = healthComponent.health.subtract(shotComponent.damage.value());
                    healthComponent.lastHit = engine.loop().time();
                    healthComponent.damageType = DamageType.SHOOT;
                    endShot(engine, shot, shotComponent);
                }
            }
            for (final var collider : engine.environment().fetchAll(OBSTACLES)) {
                if (collider.intersects(shot)) {
                    endShot(engine, shot, shotComponent);
                    engine.graphics().smoke().emit(
                        Bounds.atPosition(shot.position(), 8, 8),
                        shot.get(PhysicsComponent.class).velocity.invert(),
                        2, Color.WHITE);
                    if (engine.navigation().searchAtPosition(shot.position()).checkingFor(Archetype.ofSpacial(OrthographicWallComponent.class)).selectAny().isPresent()) {
                        engine.environment().addEntity(new Entity()
                            .add(new RenderComponent(shotComponent.impact))
                            .bounds(Pixelperfect.bounds(shot.bounds()))
                            .add(new TweenComponent(Duration.ofSeconds(8), Ease.PLATEAU_OUT))
                            .add(new TweenDestroyComponent())
                            .add(new TweenOpacityComponent()));
                    }
                }
            }
        }
    }

    private static void endShot(Engine engine, Entity shot, ShotComponent shotComponent) {
        engine.audio().playSound(shotComponent.dissolveSound, SoundOptions.playOnce().position(shot.position()));
        engine.environment().remove(shot);
    }
}
