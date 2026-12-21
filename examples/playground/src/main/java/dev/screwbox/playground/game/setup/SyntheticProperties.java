package dev.screwbox.playground.game.setup;

import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.environment.importing.ImportCondition;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.GameObject;
import dev.screwbox.tiled.Map;
import dev.screwbox.tiled.Properties;

import java.util.Set;

import static dev.screwbox.core.environment.importing.ImportCondition.sourceMatches;

public final class SyntheticProperties {

    private SyntheticProperties() {
    }

    public static void enrichMapPropertiesWithTeamInfos(final Environment environment, final Map map) {
        for (final var team : environment.fetchAllHaving(TeamInfoComponent.class)) {
            final int entityId = team.forceId();
            final TeamInfoComponent teamInfo = team.get(TeamInfoComponent.class);
            final var targetTeam = String.valueOf(teamInfo.index);
            final var teamName = String.valueOf(teamInfo.name);
            final var teamId = String.valueOf(entityId);
            final var teamColor = teamInfo.color.hex();

            for (final var properties : map.allProperties()) {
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

    public static ImportCondition<GameObject, String> hasSyntheticProperties() {
        return sourceMatches(object -> object.hasProperty("team-id"));
    }
}
