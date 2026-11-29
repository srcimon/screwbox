package dev.screwbox.playground.prototype;

import dev.screwbox.core.environment.Component;

public class AiMovementGoalComponent implements Component {

    public PerceptionTarget currentGoal = null;
    public int stickinessBonus = 15;
}
