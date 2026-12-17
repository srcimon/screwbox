package dev.screwbox.core.environment.physics;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;

import java.io.Serial;

/**
 * Lets {@link PhysicsComponent physics entities} slip around corners rather than make them stuck.
 *
 * @since 3.44.0
 */
public class CornerSlideComponent implements Component {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Maximum distance that can be slide. Note that actual distance is also limited by {@link Entity} size.
     */
    public double graceDistance = 14;

    /**
     * Velocity of applied slides.
     */
    public double velocity = 50;
}
