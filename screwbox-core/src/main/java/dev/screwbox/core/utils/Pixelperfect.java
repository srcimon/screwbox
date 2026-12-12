package dev.screwbox.core.utils;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;

import static java.lang.Math.ceil;
import static java.lang.Math.floor;

/**
 * Calculates pixel-perfect values and {@link Vector positions}.
 */
public final class Pixelperfect {

    private Pixelperfect() {
    }

    /**
     * Caclulates a pixel-perfect value using the specified zoom.
     *
     * @since 4.42.0
     */
    //TODO get rid of
    public static double zoomedValue(final double value, final double zoom) {
        final double factor = zoom / 16.0;
        return floor(value * factor) / factor;
    }

    /**
     * Caclulates a pixel-perfect {@link Vector position} using the specified zoom.
     *
     * @since 4.42.0
     */
    //TODO get rid of
    public static Vector zoomedVector(final Vector vector, final double zoom) {
        return Vector.of(zoomedValue(vector.x(), zoom), zoomedValue(vector.y(), zoom));
    }

    /**
     * Caclulates a pixel-perfect value. Will snap the value to 1 / 16 of a pixel which eliminates mostly all rounding
     * errors when drawing.
     */
    public static double value(final double value) {
        return floor(value * 16.0) / 16.0;
    }

    /**
     * Caclulates a pixel-perfect {@link Vector position}. Will snap the axis values to1 / 16 of a pixel which
     * eliminates mostly all rounding errors when drawing.
     */
    public static Vector vector(final Vector vector) {
        return Vector.of(value(vector.x()), value(vector.y()));
    }

    /**
     * Caclulates pixel-perfect {@link Bounds}.
     */
    public static Bounds bounds(final Bounds bounds) {
        final double x = floor(bounds.origin().x() / 2.0) * 2.0;
        final double y = floor(bounds.origin().y() / 2.0) * 2.0;
        return Bounds.atOrigin(x, y,
            ceil((bounds.width() + bounds.origin().x() - x) / 2.0) * 2.0,
            ceil((bounds.height() + bounds.origin().y() - y) / 2.0) * 2.0);
    }
}
