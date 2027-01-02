package dev.screwbox.playground.game.content.landscape.pits;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.playground.game.content.PlayerComponent;
import dev.screwbox.playground.game.content.health.DamageType;
import dev.screwbox.playground.game.content.health.HealthComponent;

public class PitSystem implements EntitySystem {

    private static final Archetype PLAYERS = Archetype.ofSpacial(HealthComponent.class, PlayerComponent.class);
    private static final Archetype PITS = Archetype.ofSpacial(PitComponent.class);

    @Override
    public void update(Engine engine) {
        final var pits = engine.environment().fetchAll(PITS);
        if (pits.isEmpty()) {
            return;
        }

        for (final var player : engine.environment().fetchAll(PLAYERS)) {
            for (final var pit : pits) {
                if (pit.contains(player)) {
                    HealthComponent health = player.get(HealthComponent.class);
                    health.damageType = DamageType.FALL;
                    health.health = Percent.zero();
                }
            }
        }
    }
}
