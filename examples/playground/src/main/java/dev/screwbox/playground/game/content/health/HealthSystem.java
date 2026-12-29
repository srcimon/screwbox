package dev.screwbox.playground.game.content.health;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.ui.NotificationDetails;
import dev.screwbox.playground.design.InGameNotificationDesign;
import dev.screwbox.playground.game.content.PlayerComponent;
import dev.screwbox.playground.game.content.TeamInfoComponent;
import dev.screwbox.playground.game.content.gamemodes.ctf.FlagCarrierComponent;

public class HealthSystem implements EntitySystem {

    private static final Archetype LIVING = Archetype.of(HealthComponent.class, PlayerComponent.class);
    private static final Archetype TEAM_INFOS = Archetype.of(TeamInfoComponent.class);

    @Override
    public void update(Engine engine) {
        final Environment environment = engine.environment();

        for (final var beeing : environment.fetchAll(LIVING)) {
            final var health = beeing.get(HealthComponent.class);
            if (health.health.isZero()) {
                final var player = beeing.get(PlayerComponent.class);
                int teamIndex = environment.fetchById(player.teamId).get(TeamInfoComponent.class).index;
                player.deathTime = engine.loop().time();
                beeing.remove(FlagCarrierComponent.class);
                addToHeaven(engine, beeing, player);
                environment.remove(beeing);
                Entity killerEntity = environment.fetchById(health.lastHitOrigin);
                PlayerComponent killerPlayer = killerEntity.get(PlayerComponent.class);
                var killerName = killerPlayer.name;
                var killerTeamIndex = environment.fetchById(killerPlayer.teamId).get(TeamInfoComponent.class).index;
                engine.ui().showNotification(NotificationDetails.text("%s killed %s".formatted(
                    InGameNotificationDesign.colorCode(killerName, killerTeamIndex),
                    InGameNotificationDesign.colorCode(player.name, teamIndex)
                )));
            }
        }
    }

    private static void addToHeaven(Engine engine, Entity beeing, PlayerComponent player) {
        for (final var teamInfoEntity : engine.environment().fetchAll(TEAM_INFOS)) {
            var teamInfo = teamInfoEntity.get(TeamInfoComponent.class);
            if (teamInfoEntity.forceId() == player.teamId) {
                teamInfo.deadPlayers.add(beeing);
                return;
            }
        }
    }
}
