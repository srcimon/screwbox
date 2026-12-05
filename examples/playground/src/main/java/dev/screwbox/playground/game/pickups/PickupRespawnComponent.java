package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.Time;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;

//TODO use for player respawn?
public class PickupRespawnComponent implements Component {

    public Entity entity;
    public Time activationTime;
}
