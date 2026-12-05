package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.environment.Component;

public class PickupComponent implements Component {

    public enum Type {
        HEALTH
    }

    public Type type;
}
