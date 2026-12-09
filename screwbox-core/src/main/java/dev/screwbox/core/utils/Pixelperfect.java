package dev.screwbox.core.utils;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;

import static java.lang.Math.ceil;
import static java.lang.Math.floor;

public final class Pixelperfect {

    private Pixelperfect() {
    }

    public static double scaledValue(final double value, final double scale) {
        final double artZoom = scale / 2.0;
        return floor(value * artZoom) / artZoom;
    }

    public static Vector scaledVector(final Vector vector, final double scale) {
        return Vector.of(scaledValue(vector.x(), scale), scaledValue(vector.y(), scale));
    }


    public static double value(final double value) {
        return floor(value * 16.0) / 16.0;
    }

    public static Vector vector(final Vector vector) {
        return Vector.of(value(vector.x()), value(vector.y()));
    }

    public static Bounds bounds(final Bounds bounds) {
        final double x = floor(bounds.origin().x() / 2.0) * 2.0;
        final double y = floor(bounds.origin().y() / 2.0) * 2.0;
        return Bounds.atOrigin(x, y,
            ceil((bounds.width() + bounds.origin().x() - x) / 2.0) * 2.0,
            ceil((bounds.height() + bounds.origin().y() - y) / 2.0) * 2.0);
    }
}
