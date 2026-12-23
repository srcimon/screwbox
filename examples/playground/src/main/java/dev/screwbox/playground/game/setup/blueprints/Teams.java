package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.ComplexBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.Cache;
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

    //TODO try to reuse existing sprites

    public static void main(String[] args) {
        System.out.println(Color.BLUE.rgb());
        System.out.println(Color.BLUE.adjustBrightness(1.0).rgb());
    }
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
                .replaceColor(Color.hex("#cc00cc"), team.color().adjustBrightness(-0.3))//TODO Color.darker(),
                .replaceColor(Color.hex("#ff40ff"), team.color().adjustBrightness(0.3))//TODO Color.bighter()
            );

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
