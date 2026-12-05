package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.Engine;
import dev.screwbox.core.audio.SoundBundle;
import dev.screwbox.core.audio.SoundOptions;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.playground.game.teams.PlayerComponent;

import java.util.List;

//TODO generalize respawning into shippable feature
public class PickupSystem implements EntitySystem {

    private static final Archetype PICKUPS = Archetype.ofSpacial(PickupComponent.class);
    private static final Archetype PLAYERS = Archetype.ofSpacial(PlayerComponent.class);
    private static final Archetype RESPAWNS = Archetype.of(SpawnComponent.class);

    @Override
    public void update(Engine engine) {
        final var players = engine.environment().fetchAll(PLAYERS);

        for (final var respawn : engine.environment().fetchAll(RESPAWNS)) {
            final var config = respawn.get(SpawnComponent.class);
            if (config.activationTime.isBefore(engine.loop().time())) {
                engine.environment()
                    .addEntity(config.entity)
                    .remove(respawn);
            }
        }
        for (final var pickup : engine.environment().fetchAll(PICKUPS)) {
            processPickup(engine, pickup, players);
        }
    }

    private static void processPickup(Engine engine, Entity pickup, List<Entity> players) {
        for (final var player : players) {
            if (player.intersects(pickup)) {
                final var config = pickup.get(PickupComponent.class);
                if (config.type.canBePickedUpBy(player)) {
                    config.type.getPickedUpBy(player);
                    engine.audio().playSound(SoundBundle.PLING, SoundOptions.playOnce().position(pickup.position()));
                    engine.environment()
                        .addEntity(new Entity().add(new SpawnComponent(), respawn -> {
                            respawn.entity = pickup;
                            respawn.activationTime = config.respawnDuration.addTo(engine.loop().time());
                        }))
                        .remove(pickup);
                }
                return;
            }
        }
    }
}
