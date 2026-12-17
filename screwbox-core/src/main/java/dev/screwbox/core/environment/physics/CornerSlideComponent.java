package dev.screwbox.core.environment.physics;

import dev.screwbox.core.environment.Component;

import java.io.Serial;

//TODO document and changelog

/**
 * Lets {@link PhysicsComponent physics entities} slip around corners rather than make them stuck.
 *
 * @since 3.44.0
 */
public class CornerSlideComponent implements Component {

    @Serial
    private static final long serialVersionUID = 1L;

    public double graceDistance = 40;

    public double velocity = 50;
}
