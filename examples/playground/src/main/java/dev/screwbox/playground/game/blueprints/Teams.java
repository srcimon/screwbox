package dev.screwbox.playground.game.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.ComplexBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.Cache;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.content.DynamicSpriteComponent;
import dev.screwbox.playground.game.content.PlayerComponent;
import dev.screwbox.playground.game.content.TeamInfoComponent;
import dev.screwbox.tiled.Map;
import dev.screwbox.tiled.Tileset;

import java.util.ArrayList;
import java.util.List;

import static dev.screwbox.playground.design.Shaders.HURT;
import static java.util.Objects.isNull;

public record Teams(GameConfig gameConfig) implements ComplexBlueprint<Map> {

    @Override
    public List<Entity> assembleFrom(final Map map, final IdPool idPool) {
        Cache<Color, Tileset> colorizedTilesets = new Cache<>();
        final var teams = new ArrayList<Entity>();
        int teamIndex = 0;
        for (var team : gameConfig.teams()) {
            int teamId = idPool.allocateId();
            final int currentTeamIndex = teamIndex;

            var tileset = colorizedTilesets.getOrElse(team.color(), () -> Tileset.fromJson("tilesets/player.json")
                .replaceColor(Color.MAGENTA, team.color())
                .replaceColor(Color.hex("#cc00cc"), team.color().darker())
                .replaceColor(Color.hex("#ff40ff"), team.color().brighter()));

            tileset.all().forEach(tile -> tile.compileShader(HURT));

            teams.add(new Entity(teamId)
                .name("base (%s)".formatted(team.name()))
                .add(new TeamInfoComponent(), teamInfo -> {
                    for (final var playerConfig : team.players()) {
                        final var bluprint = isNull(playerConfig.humanPlayerId()) ? new Bot() : new Human();
                        var player = bluprint.assembleFrom(playerConfig, idPool);

                        player
                            .bounds(Bounds.$$(0, 0, 10, 8))
                            .add(new PlayerComponent(), config -> {
                                config.teamId = teamId;
                                config.name = playerConfig.name();
                            })
                            .add(new RenderComponent(), config -> {
                                config.isSortOrthographic = true;
                                config.offset = Vector.y(-2);
                            })
                            .add(new DynamicSpriteComponent(), config -> {
                                config.tileset = tileset;
                                config.standingFront = tileset.findByName("standing-front");
                                config.standingLeftFront = tileset.findByName("standing-left-front");
                                config.standingRightFront = tileset.findByName("standing-right-front");
                                config.standingRight = tileset.findByName("standing-right");
                                config.standingLeft = tileset.findByName("standing-left");
                                config.standingBack = tileset.findByName("standing-back");
                                config.standingLeftBack = tileset.findByName("standing-left-back");
                                config.standingRightBack = tileset.findByName("standing-right-back");

                                config.walkingRight = tileset.findByName("walking-right");
                                config.walkingLeft = tileset.findByName("walking-left");
                                config.walkingFront = tileset.findByName("walking-front");
                                config.walkingLeftFront = tileset.findByName("walking-left-front");
                                config.walkingRightFront = tileset.findByName("walking-right-front");
                                config.walkingBack = tileset.findByName("walking-back");
                                config.walkingLeftBack = tileset.findByName("walking-left-back");
                                config.walkingRightBack = tileset.findByName("walking-right-back");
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
