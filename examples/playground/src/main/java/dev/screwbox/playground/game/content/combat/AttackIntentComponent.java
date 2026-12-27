package dev.screwbox.playground.game.content.combat;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Component;

public class AttackIntentComponent implements Component {

    public final Vector direction;

    public AttackIntentComponent(final Vector direction) {
        this.direction = direction;
    }
}
