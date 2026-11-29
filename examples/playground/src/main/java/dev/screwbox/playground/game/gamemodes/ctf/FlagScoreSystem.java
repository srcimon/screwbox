package dev.screwbox.playground.game.gamemodes.ctf;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.ui.NotificationDetails;
import dev.screwbox.playground.design.InGameNotificationDesign;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;

import java.util.List;

import static dev.screwbox.core.ui.NotificationDetails.text;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

//TODO refactor and test
public class FlagScoreSystem implements EntitySystem {

    private static final Archetype FLAGS = Archetype.ofSpacial(FlagComponent.class);
    private static final Archetype CAPTURE_ZONES = Archetype.ofSpacial(CaptureZoneComponent.class);
    private static final Archetype PLAYERS = Archetype.ofSpacial(PlayerComponent.class);

    @Override
    public void update(Engine engine) {
        final List<Entity> players = engine.environment().fetchAll(PLAYERS);
        List<Entity> allFlags = engine.environment().fetchAll(FLAGS);
        for (final var flagEntity : allFlags) {
            final var flag = flagEntity.get(FlagComponent.class);
            if (nonNull(flag.carriedById)) {
                handleCarriedFlag(engine, flagEntity, flag);
            }
            if (nonNull(flag.carriedById)) {
                checkAndHandleFlagScore(engine, flagEntity, flag, allFlags);
            }
            if (isNull(flag.carriedById)) {
                checkAndHandleFlagRescue(engine, flagEntity, players, flag);
                checkAndHandleFlagSteal(engine, flagEntity, players, flag);
            }
        }
    }


    private static void checkAndHandleFlagScore(Engine engine, Entity flagEntity, FlagComponent
        flag, List<Entity> allFlags) {
        for (final var captureZone : engine.environment().fetchAll(CAPTURE_ZONES)) {
            if (captureZone.intersects(flagEntity) && captureZone.get(CaptureZoneComponent.class).teamId != flag.teamId) {
                final var carrier = engine.environment().fetchById(flag.carriedById);
                carrier.remove(FlagCarrierComponent.class);
                int carrierTeamId = carrier.get(PlayerComponent.class).teamId;
                var carrierTeam = engine.environment().fetchById(carrierTeamId).get(TeamInfoComponent.class);
                if (areHallAtHome(carrierTeamId, allFlags)) {
                    carrierTeam.score++;
                    retrieveFlag(engine, flagEntity, flag);
                    engine.ui().showNotification(text("team %s captured the enemy teams flag".formatted(InGameNotificationDesign.colorCode(carrierTeam.name, carrierTeam.index))));
                }
            }
        }
    }

    private static boolean areHallAtHome(int carrierTeamId, List<Entity> allFlags) {
        for (final var flag : allFlags) {
            FlagComponent config = flag.get(FlagComponent.class);
            if (config.teamId == carrierTeamId && config.isStolen) {
                return false;
            }
        }
        return true;
    }

    private static void checkAndHandleFlagSteal(Engine engine, Entity flagEntity, List<Entity> players, FlagComponent flag) {
        for (final var player : players) {
            if (player.touches(flagEntity)) {
                if (!player.hasComponent(FlagCarrierComponent.class) && player.get(PlayerComponent.class).teamId != flag.teamId) {
                    var teamInfo = engine.environment().fetchById(flag.teamId).get(TeamInfoComponent.class);
                    engine.ui().showNotification(text("flag of team %s was stolen".formatted(InGameNotificationDesign.colorCode(teamInfo.name, teamInfo.index))));
                    flag.carriedById = player.forceId();
                    flag.isStolen = true;
                    player.add(new FlagCarrierComponent());
                }
            }
        }
    }

    private static void checkAndHandleFlagRescue(Engine engine, Entity
        flagEntity, List<Entity> players, FlagComponent flag) {
        for (final var player : players) {
            if (flag.isStolen && player.touches(flagEntity) && player.get(PlayerComponent.class).teamId == flag.teamId) {
                var teamInfo = engine.environment().fetchById(flag.teamId).get(TeamInfoComponent.class);
                engine.ui().showNotification(text("flag of team %s was rescued".formatted(InGameNotificationDesign.colorCode(teamInfo.name, teamInfo.index))));
                retrieveFlag(engine, flagEntity, flag);
            }
        }
    }

    private static void retrieveFlag(Engine engine, Entity flagEntity, FlagComponent flag) {
        flag.carriedById = null;
        flag.isStolen = false;
        Entity homeZone = engine.environment().fetchById(flag.homeZoneId);
        flagEntity.moveTo(homeZone.position());
    }

    private static void handleCarriedFlag(Engine engine, Entity flagEntity, FlagComponent flag) {
        engine.environment().tryFetchById(flag.carriedById).ifPresentOrElse(
            carrier -> flagEntity.moveTo(carrier.position()),
            () -> flag.carriedById = null);
    }
}
