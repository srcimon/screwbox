package dev.screwbox.playground.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;

public interface AiObjective {

    Archetype targets();

    boolean matches(Entity aiEntity, Entity goal, Engine engine);//TODO need engine?

    Percent priority(Entity goal);
}
