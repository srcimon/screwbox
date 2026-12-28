package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.Duration;
import dev.screwbox.core.environment.Component;

public class PickupComponent implements Component {

    public PickupAvailability availability;
    public PickupEffect effect;

    public PickupType type;
    public Duration respawnDuration;
}
