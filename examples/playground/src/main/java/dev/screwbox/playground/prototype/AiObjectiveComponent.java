package dev.screwbox.playground.prototype;

import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.utils.Scheduler;

import java.util.ArrayList;
import java.util.List;

public class AiObjectiveComponent implements Component {

    public List<AiObjective> objectives = new ArrayList<>();
    public AiObjective activeObjective = null;

    public Scheduler scheduler = Scheduler.ofMillis(100);
    public Percent priorityRandomness = Percent.of(0.1);
    public boolean usePathMovement = true;

}
