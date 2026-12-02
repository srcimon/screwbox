package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.utils.Scheduler;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

public class AiObjectiveComponent implements Component {

    @Serial
    private static final long serialVersionUID = 1L;

    public transient List<AiObjective> objectives = new ArrayList<>();
    public AiObjective activeObjective = null;

    public Scheduler scheduler = Scheduler.ofMillis(100);
    public double closeRangeRadius = 128;
    public int priorityRandomness = 5;

    //TODO Serialize roundtrip test

    @Serial
    private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        objectives = (List<AiObjective>) in.readObject();
    }

    @Serial
    private void writeObject(final ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeObject(new ArrayList<>(objectives));
    }
}
