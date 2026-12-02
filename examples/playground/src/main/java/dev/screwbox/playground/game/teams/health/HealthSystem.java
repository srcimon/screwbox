package dev.screwbox.playground.game.teams.health;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.ui.NotificationDetails;
import dev.screwbox.playground.design.InGameNotificationDesign;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.teams.HeavenComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;

public class HealthSystem implements EntitySystem {

    private static final Archetype LIVING = Archetype.of(HealthComponent.class, PlayerComponent.class);
    private static final Archetype HEAVENS = Archetype.of(HeavenComponent.class);

    @Override
    public void update(Engine engine) {
        final Environment environment = engine.environment();

        for (final var beeing : environment.fetchAll(LIVING)) {
            if (beeing.get(HealthComponent.class).health.isZero()) {
                final var player = beeing.get(PlayerComponent.class);
                int teamIndex = environment.fetchById(player.teamId).get(TeamInfoComponent.class).index;
                player.deathTime = engine.loop().time();
                beeing.remove(FlagCarrierComponent.class);
                addToHeaven(engine, beeing, player);
                environment.remove(beeing);

                engine.ui().showNotification(NotificationDetails.text("%s has been killed".formatted(
                    InGameNotificationDesign.colorCode(player.name, teamIndex))));
            }
        }
    }

    private static void addToHeaven(Engine engine, Entity beeing, PlayerComponent player) {
        for (final var heavenEntity : engine.environment().fetchAll(HEAVENS)) {
            var heaven = heavenEntity.get(HeavenComponent.class);
            if (heaven.teamId == player.teamId) {
                heaven.players.add(beeing);
                return;
            }
        }
    }
}
