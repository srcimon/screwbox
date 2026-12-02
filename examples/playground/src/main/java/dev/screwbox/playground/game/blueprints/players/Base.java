package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.tiled.GameObject;

import java.util.ArrayList;

import static java.util.Objects.isNull;

public record Base(GameConfig gameConfig) implements AdvancedBlueprint<GameObject> {

    @Override
    public Entity assembleFrom(final GameObject object, final IdPool idPool) {
        var teamIndex = object.properties().getInt("team");
        var team = gameConfig.teams().get(teamIndex);
        int teamId = idPool.allocateId();

        return new Entity(teamId)
            .name("base (%s)".formatted(team.name()))
            .add( new TeamInfoComponent(), teamInfo -> {
                teamInfo.color = team.color();
                teamInfo.name = team.name();
                teamInfo.index = teamIndex;
            })
            .add(new HeavenComponent(), heaven -> heaven.players = createPlayers(object, idPool, team, teamId));
    }

    private static ArrayList<Entity> createPlayers(GameObject object, IdPool idPool, GameConfig.TeamConfig team, int teamId) {
        var players = new ArrayList<Entity>();
        for (final var playerConfig : team.players()) {
            var player = isNull(playerConfig.humanPlayerId())
                ? new Bot().assembleFrom(playerConfig, idPool)
                : new HumanPlayer().assembleFrom(playerConfig, idPool);

            player.add(new PlayerComponent(), config -> {
                    config.teamId = teamId;
                    config.name = playerConfig.name();
                })
                .add(new RenderComponent(Sprite.placeholder(team.color(), Size.square(10))), config -> {
                    config.options = SpriteDrawOptions.originalSize().drawOrder(object.layer().order());
                    config.isSortOrthographic = true;
                });
            players.add(player);
        }
        return players;
    }
}
