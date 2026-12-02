package dev.screwbox.playground.game.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.blueprints.players.Player;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.GameObject;

public record Homebase(GameConfig gameConfig) implements AdvancedBlueprint<GameObject> {

    @Override
    public Entity assembleFrom(final GameObject object, final IdPool idPool) {
        int teamIndex = object.properties().getInt("team");
        var team = gameConfig.teams().get(teamIndex);
        int id = idPool.allocateId();
        final var heaven = new HeavenComponent();
        for (final var playerConfig : team.players()) {
            int drawOrder = object.layer().order();
            heaven.deadPlayers.add(new Player(team, id, drawOrder).assembleFrom(playerConfig, idPool));
        }//TODO move players outside
        return new Entity(id)
            .name("homebase (team %s)".formatted(team))
            .add(heaven)
            .add(new TeamInfoComponent(), component -> {
                component.color = team.color();
                component.name = team.name();
                component.index = teamIndex;
                component.size = team.players().size();
            });
    }
}
