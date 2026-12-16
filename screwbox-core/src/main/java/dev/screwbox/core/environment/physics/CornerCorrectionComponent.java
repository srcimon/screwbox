package dev.screwbox.core.environment.physics;

import dev.screwbox.core.environment.Component;

import java.io.Serial;

//TODO document and changelog
public class CornerCorrectionComponent implements Component {

    @Serial
    private static final long serialVersionUID = 1L;

    public double graceDistance = 40;

    public double velocity = 50;
}
