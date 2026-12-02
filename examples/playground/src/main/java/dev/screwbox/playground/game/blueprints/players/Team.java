package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.ComplexBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.Map;

import java.util.ArrayList;
import java.util.List;

public record Team(GameConfig gameConfig) implements ComplexBlueprint<Map> {

    @Override
    public List<Entity> assembleFrom(final Map map, final IdPool idPool) {
        List<Entity> entities = new ArrayList<>();
        final int playerDrawOrder = map.layerWithName("objects").orElseThrow().order();//TODO ugly
        int teamIndex = 0;
        for (final var team : gameConfig.teams()) {
            final var teamInfo = new TeamInfoComponent();
            teamInfo.color = team.color();
            teamInfo.name = team.name();
            teamInfo.index = teamIndex;

            int teamId = idPool.allocateId();
            var players = new ArrayList<Entity>();
            team.players().stream()
                .map(playerConfig -> new Player(team, teamId, playerDrawOrder).assembleFrom(playerConfig, idPool))
                .forEach(players::add);

            entities.add(new Entity(teamId)
                .name("team (%s)".formatted(team.name()))
                .add(teamInfo)
                .add(new HeavenComponent(), heaven -> heaven.deadPlayers = players));


            teamIndex++;
        }
        return entities;
    }
}
