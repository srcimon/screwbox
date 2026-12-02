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
import dev.screwbox.playground.game.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagComponent;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.prototype.AiObjectiveComponent;
import dev.screwbox.playground.game.teams.BotComponent;
import dev.screwbox.playground.game.teams.HumanComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.ai.AttackComponent;
import dev.screwbox.playground.game.teams.ai.DefenseSpotComponent;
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
            player.add(new BotComponent(), bot -> bot.isDefensive = playerConfig.isDefensive());
            player.add(new AiObjectiveComponent(), config -> config.objectives = List.of(
                returnWithEnemeyFlagObjective(),
                rescueAlliedFlagObjective(),
                attackEnemyFlagCarrierObjective(),
                attackNearbyWoundedEnemies(),
                defendAlliedFlagCarriersObjective(),
                defendAlliedBaseObjective(),
                captureEnemyFlagObjective()));
        }
        return player;
    }

    private static AiObjective attackEnemyFlagCarrierObjective() {
        return AiObjective
            .targetClasses(FlagCarrierComponent.class)
            .closeRangePriority(80)
            .longRangePriority(60)
            .stickyness(10)
            .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId);
    }

    private static AiObjective attackNearbyWoundedEnemies() {
        return AiObjective
            .targetClasses(PlayerComponent.class, HealthComponent.class)
            .closeRangePriority(20)
            .longRangePriority(0)
            .stickyness(30)
            .where((bot, target) -> target.get(HealthComponent.class).health.value() <= 0.3)
            .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId);
    }

    private static AiObjective returnWithEnemeyFlagObjective() {
        return AiObjective
            .targetClasses(CaptureZoneComponent.class)
            .priority(100)
            .stickyness(30)
            .where((bot, target) -> bot.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(CaptureZoneComponent.class).teamId == bot.get(PlayerComponent.class).teamId);
    }

    private static AiObjective captureEnemyFlagObjective() {
        return AiObjective
            .targetClasses(FlagComponent.class)
            .closeRangePriority(50)
            .longRangePriority(10)
            .stickyness(10)
            .where((bot, target) -> !bot.get(BotComponent.class).isDefensive)
            .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> !target.get(FlagComponent.class).isStolen)
            .where((bot, target) -> target.get(FlagComponent.class).teamId != bot.get(PlayerComponent.class).teamId);
    }

    private static AiObjective defendAlliedBaseObjective() {
        return AiObjective
            .targetClasses(DefenseSpotComponent.class)
            .priority(10)
            .stickyness(10)
            .where((bot, target) -> bot.get(BotComponent.class).isDefensive)
            .where((bot, target) -> bot.get(PlayerComponent.class).teamId == target.get(DefenseSpotComponent.class).teamId)
            .where((bot, target) -> target.get(DefenseSpotComponent.class).occupantId == null || target.get(DefenseSpotComponent.class).occupantId == bot.forceId());
    }

    private static AiObjective defendAlliedFlagCarriersObjective() {
        return AiObjective
            .targetClasses(FlagCarrierComponent.class)
            .closeRangePriority(80)
            .longRangePriority(60)
            .stickyness(10)
            .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId);
    }

    private static AiObjective rescueAlliedFlagObjective() {
        return AiObjective
            .targetClasses(FlagComponent.class)
            .closeRangePriority(100)
            .longRangePriority(80)
            .stickyness(10)
            .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(FlagComponent.class).isStolen)
            .where((bot, target) -> target.get(FlagComponent.class).carriedById == null)
            .where((bot, target) -> target.get(FlagComponent.class).teamId == bot.get(PlayerComponent.class).teamId);
    }

}
