package dev.screwbox.playground.prototype;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Entity;

import java.util.List;

@FunctionalInterface
public interface AiSensor {

    List<PerceptionTarget> fetchTargets(Entity source, Engine engine);
}
