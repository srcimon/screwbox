package dev.screwbox.playground.prototype;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.utils.Scheduler;

import java.util.ArrayList;
import java.util.List;

public class AiObjectiveComponent implements Component {

    public List<AiObjective> objectives = new ArrayList<>();
    public AiObjective activeObjective = null;

    public Scheduler scheduler = Scheduler.ofMillis(100);
    //CURRENT GOAL -> lies within movementGoal
    public boolean usePathMovement = true;

}
