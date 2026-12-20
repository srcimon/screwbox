package dev.screwbox.playground.game.teams.attacks;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Component;

public class AttackIntentComponent implements Component {

    public final Vector direction;

    public AttackIntentComponent(final Vector direction) {
        this.direction = direction;
    }
}
