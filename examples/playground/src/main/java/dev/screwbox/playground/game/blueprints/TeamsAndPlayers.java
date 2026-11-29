package dev.screwbox.playground.game.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.ai.PathMovementComponent;
import dev.screwbox.core.environment.controls.MovementControlComponent;
import dev.screwbox.core.environment.importing.ComplexBlueprint;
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
import dev.screwbox.core.utils.ListUtil;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.prototype.AiObjectiveComponent;
import dev.screwbox.playground.game.prototype.objectives.AttackEnemyFlagCarrierObjective;
import dev.screwbox.playground.game.prototype.objectives.AttackNearbyWoundedEnemyObjective;
import dev.screwbox.playground.game.prototype.objectives.BringEnemyFlagHomeObjective;
import dev.screwbox.playground.game.prototype.objectives.CaptureEnemyFlagObjective;
import dev.screwbox.playground.game.prototype.objectives.DefendAlliedFlagCarrierObjective;
import dev.screwbox.playground.game.prototype.objectives.DefendAlliedBaseObjective;
import dev.screwbox.playground.game.prototype.objectives.RescueAlliedFlagObjective;
import dev.screwbox.playground.game.teams.BotComponent;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.HumanComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.playground.game.teams.ai.AttackComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;
import dev.screwbox.tiled.Map;
import dev.screwbox.tiled.Properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record TeamsAndPlayers(GameConfig gameConfig) implements ComplexBlueprint<Map> {

    //TODO move into gameconfig
    private static final List<String> NAMES = List.of("Russel", "Davi", "Sonora", "Scott", "Gwendel");


    @Override
    public List<Entity> assembleFrom(final Map map, final IdPool idPool) {
        List<Entity> entities = new ArrayList<>();
        final int playerDrawOrder = map.layerWithName("objects").orElseThrow().order();
        int viewportId = 0;
        HeavenComponent heaven = new HeavenComponent();
        int teamIndex = 0;
        for (final var team : gameConfig.teams()) {
            final var teamInfo = new TeamInfoComponent();
            teamInfo.color = team.color();
            teamInfo.name = team.name();
            teamInfo.index = teamIndex;

            int entityId = idPool.allocateId();
            addTeamSpecificProperties(map.allProperties(), entityId, teamInfo);
            entities.add(new Entity(entityId).add(teamInfo));

            for (int i = 0; i < team.teamSize(); i++) {
                var player = new Entity(idPool.allocateId());
                player
                    .add(new PlayerComponent(), config -> {
                        config.teamId = entityId;
                        config.name = ListUtil.pickRandom(NAMES);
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
                if (i == 0 && gameConfig.humanTeamName().equals(team.name())) {
                    player
                        .add(new HumanComponent(viewportId))
                        .add(new MovementControlComponent(), m -> m.maxSpeed = 70)
                        .add(new CameraLeadComponent())
                        .add(new CameraTargetComponent(viewportId, 2));

                } else {
                    player.add(new AiObjectiveComponent(), config -> {
                        config.objectives = List.of(
                            new CaptureEnemyFlagObjective(),
                            new BringEnemyFlagHomeObjective(),
                            new DefendAlliedFlagCarrierObjective(),
                            new AttackEnemyFlagCarrierObjective(),
                            new DefendAlliedBaseObjective(),
                            new RescueAlliedFlagObjective(),
                            new AttackNearbyWoundedEnemyObjective()
                        );//TODO Reflections.findImplementationsWithinPackage("name", Demo.class);
                    });
                    player.add(new BotComponent());
                }
                if (player.hasComponent(HumanComponent.class)) {
                    viewportId++;
                }
                heaven.deadPlayers.add(player);
            }
            teamIndex++;
        }
        entities.add(new Entity().add(heaven));
        return entities;
    }

    private static void addTeamSpecificProperties(final Set<Properties> mapProperties, final int entityId, final TeamInfoComponent teamInfo) {
        final var targetTeam = String.valueOf(teamInfo.index);
        final var teamName = String.valueOf(teamInfo.name);
        final var teamId = String.valueOf(entityId);
        final var teamColor = teamInfo.color.hex();

        for (final var properties : mapProperties) {
            properties.tryGetString("team")
                .filter(value -> value.equals(targetTeam))
                .ifPresent(sourceValue -> {
                    properties.add("team-id", teamId);
                    properties.add("team-color", teamColor);
                    properties.add("team-name", teamName);
                });
        }
    }
}
