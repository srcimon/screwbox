package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.ComplexBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.Map;
import dev.screwbox.tiled.Properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record TeamsAndPlayers(GameConfig gameConfig) implements ComplexBlueprint<Map> {

    @Override
    public List<Entity> assembleFrom(final Map map, final IdPool idPool) {
        List<Entity> entities = new ArrayList<>();
        final int playerDrawOrder = map.layerWithName("objects").orElseThrow().order();
        HeavenComponent heaven = new HeavenComponent();
        int teamIndex = 0;
        for (final var team : gameConfig.teams()) {
            final var teamInfo = new TeamInfoComponent();
            teamInfo.color = team.color();
            teamInfo.name = team.name();
            teamInfo.index = teamIndex;

            int teamId = idPool.allocateId();
            addTeamSpecificProperties(map.allProperties(), teamId, teamInfo);
            entities.add(new Entity(teamId).add(teamInfo));

            for (final var playerConfig : team.players()) {
                heaven.deadPlayers.add(new Player(team, teamId, playerDrawOrder).assembleFrom(playerConfig, idPool));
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
