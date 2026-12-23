package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.ComplexBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.playground.game.setup.GameConfig;
import dev.screwbox.playground.game.teams.DynamicSpriteComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.Map;
import dev.screwbox.tiled.Tileset;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.isNull;

public record Teams(GameConfig gameConfig) implements ComplexBlueprint<Map> {
    @Override
    public List<Entity> assembleFrom(final Map map, final IdPool idPool) {
        final var tileset = Tileset.fromJson("tilesets/player.json");

        final var teams = new ArrayList<Entity>();
        int teamIndex = 0;
        for (var team : gameConfig.teams()) {
            int teamId = idPool.allocateId();

            final int currentTeamIndex = teamIndex;
            teams.add(new Entity(teamId)
                .name("base (%s)".formatted(team.name()))
                .add(new TeamInfoComponent(), teamInfo -> {
                    for (final var playerConfig : team.players()) {
                        final var bluprint = isNull(playerConfig.humanPlayerId()) ? new Bot() : new Human();
                        var player = bluprint.assembleFrom(playerConfig, idPool);

                        player
                            .add(new PlayerComponent(), config -> {
                                config.teamId = teamId;
                                config.name = playerConfig.name();
                            })
                            .add(new RenderComponent(), config -> config.isSortOrthographic = true)
                            .add(new DynamicSpriteComponent(), config -> {
                                config.standingFront = tileset.findByName("standing-front");
                                config.standingRight = tileset.findByName("standing-right");
                            });

                        teamInfo.deadPlayers.add(player);
                    }

                    teamInfo.color = team.color();
                    teamInfo.name = team.name();
                    teamInfo.index = currentTeamIndex;
                }));
            teamIndex++;
        }
        return teams;
    }

}
