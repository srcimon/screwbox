package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.controls.MovementControlComponent;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.light.OccluderComponent;
import dev.screwbox.core.environment.navigation.AvoidanceComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.CameraLeadComponent;
import dev.screwbox.core.environment.rendering.CameraTargetComponent;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.teams.HumanComponent;
import dev.screwbox.playground.game.teams.ai.AttackComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

public class HumanPlayer implements AdvancedBlueprint<GameConfig.PlayerConfig> {

    @Override
    public Entity assembleFrom(final GameConfig.PlayerConfig playerConfig, final IdPool idPool) {
        return new Entity(idPool.allocateId())
            .bounds(Bounds.$$(0, 0, 10, 10))
            .add(new AvoidanceComponent())
            .add(new OccluderComponent(false))
            .add(new HealthComponent())
            .add(new AttackComponent())
            .add(new PhysicsComponent(), config -> config.friction = 10)
            .add(new HumanComponent(playerConfig.humanPlayerId()))
            .add(new MovementControlComponent(), m -> m.maxSpeed = 70)
            .add(new CameraLeadComponent())
            .add(new CameraTargetComponent(playerConfig.humanPlayerId(), 2));
    }
}
