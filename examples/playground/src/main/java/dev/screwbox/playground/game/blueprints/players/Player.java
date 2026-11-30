package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.ai.PathMovementComponent;
import dev.screwbox.core.environment.controls.MovementControlComponent;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.light.OccluderComponent;
import dev.screwbox.core.environment.navigation.AvoidanceComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.CameraLeadComponent;
import dev.screwbox.core.environment.rendering.CameraTargetComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.prototype.AiObjectiveComponent;
import dev.screwbox.playground.game.prototype.AiObjectives;
import dev.screwbox.playground.game.teams.BotComponent;
import dev.screwbox.playground.game.teams.HumanComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.ai.AttackComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

import java.util.List;

public record Player(GameConfig.TeamConfig team, int teamId, int playerDrawOrder) implements AdvancedBlueprint<GameConfig.PlayerConfig> {
    @Override
    public Entity assembleFrom(GameConfig.PlayerConfig playerConfig, IdPool idPool) {
        var player = new Entity(idPool.allocateId());
        player
            .add(new PlayerComponent(), config -> {
                config.teamId = teamId;
                config.name = playerConfig.name();
            })
            .bounds(Bounds.$$(0, 0, 10, 10))
            .add(new AvoidanceComponent())
            .add(new OccluderComponent(false))
            .add(new HealthComponent())
            .add(new PathMovementComponent(70, 2000))
            .add(new RenderComponent(Sprite.placeholder(team.color(), Size.square(10))), config -> {
                config.options = SpriteDrawOptions.originalSize().drawOrder(playerDrawOrder);
                config.isSortOrthographic = true;
            })
            .add(new PhysicsComponent(), config -> config.friction = 10)
            .add(new AttackComponent());
        if (playerConfig.humanPlayerId() != null) {
            player
                .add(new HumanComponent(playerConfig.humanPlayerId()))
                .add(new MovementControlComponent(), m -> m.maxSpeed = 70)
                .add(new CameraLeadComponent())
                .add(new CameraTargetComponent(playerConfig.humanPlayerId(), 2));

        } else {
            player.add(new AiObjectiveComponent(), config -> config.objectives = List.of(
                AiObjectives.BRING_ENEMY_FLAG_HOME,
                AiObjectives.RESCUE_ALLIED_FLAG_OBJECTIVE,
                AiObjectives.ATTACK_ENEMY_FLAG_CARRIER,
                AiObjectives.ATTACK_NEARBY_WOUNDED_ENEMY,
                AiObjectives.DEFEND_ALLIED_FLAG_CARRIERS_OBJECTIVE,
                playerConfig.isDefensive() ? AiObjectives.DEFEND_ALLIED_BASE : AiObjectives.CAPTURE_ENEMY_FLAG));
            player.add(new BotComponent());
        }
        return player;
    }
}
