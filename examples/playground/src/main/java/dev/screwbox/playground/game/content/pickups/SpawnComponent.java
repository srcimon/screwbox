package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.Time;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;

public class SpawnComponent implements Component {

    public Entity entity;
    public Time activationTime;
}
