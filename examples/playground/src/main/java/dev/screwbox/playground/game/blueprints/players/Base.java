package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.GameObject;

import java.util.ArrayList;

public record Base(GameConfig gameConfig) implements AdvancedBlueprint<GameObject> {

    @Override
    public Entity assembleFrom(final GameObject object, final IdPool idPool) {
        var teamIndex = object.properties().getInt("team");
        var team = gameConfig.teams().get(teamIndex);

        final var teamInfo = new TeamInfoComponent();
        teamInfo.color = team.color();
        teamInfo.name = team.name();
        teamInfo.index = teamIndex;

        int teamId = idPool.allocateId();
        var players = new ArrayList<Entity>();
        team.players().stream()
            .map(playerConfig -> new Player(team, teamId, object.layer().order()).assembleFrom(playerConfig, idPool))
            .forEach(players::add);

        return new Entity(teamId)
            .name("base (%s)".formatted(team.name()))
            .add(teamInfo)
            .add(new HeavenComponent(), heaven -> heaven.deadPlayers = players);
    }
}
