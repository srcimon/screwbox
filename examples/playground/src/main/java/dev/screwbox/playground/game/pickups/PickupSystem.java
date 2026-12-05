package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.playground.game.teams.PlayerComponent;

//TODO generalize this into shippable feature
public class PickupSystem implements EntitySystem {

    private static final Archetype PICKUPS = Archetype.ofSpacial(PickupComponent.class);
    private static final Archetype PLAYERS = Archetype.ofSpacial(PlayerComponent.class);

    @Override
    public void update(Engine engine) {
        final var players = engine.environment().fetchAll(PLAYERS);

        for (final var pickup : engine.environment().fetchAll(PICKUPS)) {
            for (final var player : players) {
                if (player.intersects(pickup)) {
                    final var config = pickup.get(PickupComponent.class);
                    if(config.type.canBePickedUpBy(player)) {
                        config.type.getPickedUpBy(player);
                        engine.environment().remove(pickup);
                    }
                }
            }
        }
    }
}
