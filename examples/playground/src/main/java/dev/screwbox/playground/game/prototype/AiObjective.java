package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;

public interface AiObjective {

    //TODO config methods using annotations?
    Archetype candidateIdentifier();

    boolean matches(Entity bot, Entity target, Engine engine);//TODO need engine?

    int priority(boolean isNearby);

    int stickynessBonus();
}
