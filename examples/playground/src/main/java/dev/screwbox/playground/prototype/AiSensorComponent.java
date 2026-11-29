package dev.screwbox.playground.prototype;

import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.utils.Scheduler;

import java.util.ArrayList;
import java.util.List;

public class AiSensorComponent implements Component {

    public Scheduler scheduler = Scheduler.ofMillis(100);
    public List<AiSensorComponent> sensors = new ArrayList<>();
    public List<PerceptionTarget> targets = new ArrayList<>();
    public PerceptionTarget currentGoal = null;
    public Percent stickinessBonus = Percent.of(15);

}
