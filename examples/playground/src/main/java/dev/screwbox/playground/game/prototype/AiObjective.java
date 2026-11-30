package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;

import java.io.Serializable;

public interface AiObjective extends Serializable {

    Archetype candidateIdentifier();

    boolean matches(Entity bot, Entity target);

    int priority(boolean isNearby);

    int stickynessBonus();
}
