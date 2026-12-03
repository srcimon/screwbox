package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.utils.Scheduler;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates dynamic rule based bot movement by constantly reevaluating {@link Objective objectives} to determin
 * the next best {@link PathMovementComponent#targetId target}.
 *
 * @since 3.42.0
 */
public class ObjectivePathingComponent implements Component {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * {@link Objective objectives} that are deciding where to go next.
     */
    public transient List<Objective> objectives = new ArrayList<>();

    /**
     * Currently active {@link Objective} that was used to set the {@link PathMovementComponent#targetId target}.
     */
    public Objective activeObjective = null;

    /**
     * {@link Scheduler} that triggers the reevaluation of the {@link PathMovementComponent#targetId target}.
     */
    public Scheduler scheduler = Scheduler.ofMillis(100);

    /**
     * Radius that marks the border between {@link Objective#closeRangePriority()} and {@link Objective#longRangePriority()}.
     */
    public double closeRangeRadius = 128;

    /**
     * Randomness that is added to the {@link Objective#priority(int)} to make decision where to go less deterministic.
     */
    public int priorityRandomness = 5;

    @Serial
    private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        objectives = (List<Objective>) in.readObject();
    }

    @Serial
    private void writeObject(final ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeObject(new ArrayList<>(objectives));
    }
}
