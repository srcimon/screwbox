package dev.screwbox.core;

import dev.screwbox.core.utils.MathUtil;
import dev.screwbox.core.utils.Validate;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * The {@link Vector} represents a position or a distance in the 2d world. The
 * coordinates cannot be changed once the {@link Vector} is created.
 */
public final class Vector implements Serializable {

    private static final Random RANDOM = new Random();
    private static final Vector ZERO = new Vector(0, 0);

    @Serial
    private static final long serialVersionUID = 1L;

    private final double x;
    private final double y;
    private double length = -1;

    /**
     * Creates a new Instance of {@link Vector} at coordinates 0:0.
     */
    public static Vector zero() {
        return ZERO;
    }

    /**
     * Creates a new Instance of {@link Vector} at the given coordinates. Short for
     * {@link #of(double, double)}
     */
    public static Vector $(final double x, final double y) {
        return of(x, y);
    }

    /**
     * Creates a new Instance of {@link Vector} at the given coordinates.
     *
     * @see #$(double, double)
     */
    public static Vector of(final double x, final double y) {
        return x == 0 && y == 0
            ? zero()
            : new Vector(x, y);
    }

    /**
     * Returns a {@link Vector} whose components are multiplied with the specified
     * factor. Applicable when {@link Vector} is used as a speed or distance unit.
     * E.g. {@code speed.multiply(2)} returns double the speed.
     */
    public Vector multiply(final double factor) {
        return Vector.of(x * factor, y * factor);
    }

    /**
     * Returns a new {@link Vector} with only an {@link Vector#x}-component.
     */
    public static Vector x(final double x) {
        return of(x, 0);
    }

    /**
     * Returns a new {@link Vector} with only an {@link Vector#y}-component.
     */
    public static Vector y(final double y) {
        return of(0, y);
    }

    private Vector(final double x, final double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the x-component of the {@link Vector}.
     */
    public double x() {
        return x;
    }

    /**
     * Returns the y-component of the {@link Vector}.
     */
    public double y() {
        return y;
    }

    /**
     * Returns a new {@link Vector} representing the sum of the current and the
     * other {@link Vector}.
     */
    public Vector add(final Vector other) {
        return add(other.x, other.y);
    }

    /**
     * Returns a new {@link Vector} representing the sum of the current
     * {@link Vector} and the given x- and y-components.
     */
    public Vector add(final double x, final double y) {
        return x == 0 && y == 0
            ? this
            : Vector.of(this.x + x, this.y + y);
    }

    /**
     * Returns a new {@link Vector} representing the sum of the current
     * {@link Vector} and the given x-component.
     */
    public Vector addX(final double xDelta) {
        return of(x + xDelta, y);
    }

    /**
     * Returns a new {@link Vector} representing the sum of the current
     * {@link Vector} and the given y-component.
     */
    public Vector addY(final double yDelta) {
        return of(x, y + yDelta);
    }

    /**
     * Returns a new {@link Vector} representing the subtraction of the current and
     * the given and the other {@link Vector}.
     */
    public Vector subtract(final Vector other) {
        return of(x - other.x, y - other.y);
    }

    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "Vector [x=%.2f, y=%.2f]", x, y);
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Double.hashCode(x);
        return prime * result + Double.hashCode(y);
    }

    /**
     * Returns {@code true} if both {@link Vector vectors} have same values. It is significantly faster than
     * {@link #equals(Object)} and should be used in performance-critical situations.
     *
     * @since 3.22.0
     */
    public boolean isSameAs(final Vector other) {
        return other.x == x && other.y == y;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        final Vector other = (Vector) obj;
        return x == other.x && y == other.y;
    }

    /**
     * Returns a new {@link Vector} with inverted X- and Y-components.
     */
    public Vector invert() {
        return Vector.of(-1 * x, -1 * y);
    }

    /**
     * Returns a new {@link Vector} with inverted X-component.
     */
    public Vector invertX() {
        return Vector.of(-1 * x, y);
    }

    /**
     * Returns a new {@link Vector} with inverted Y-component.
     */
    public Vector invertY() {
        return Vector.of(x, -1 * y);
    }

    /**
     * Calculates the distance between this and the other {@link Vector}.
     */
    public double distance(final Vector other) {
        return Math.sqrt(distanceSquared(other));
    }

    /**
     * Calculates the squared distance between this and the other {@link Vector}.
     * Slightly more performant than {@link #distance(Vector)}. Use whenever used for sorting by distance to
     * improve performance.
     *
     * @since 3.44.0
     */
    public double distanceSquared(final Vector other) {
        final double deltaX = x() - other.x;
        final double deltaY = y() - other.y;
        return deltaX * deltaX + deltaY * deltaY;
    }

    /**
     * Checks if {@link Vector} is located on coordinates 0:0.
     */
    public boolean isZero() {
        return x == 0 && y == 0;
    }

    /**
     * Returns a new {@link Vector} in the same direction but at the given length.
     * If {@link #isZero()} returns {@link #zero()}.
     */
    public Vector length(final double length) {
        Validate.zeroOrPositive(length, "length must be positive");
        if (isZero()) {
            return Vector.zero();
        }
        final double factor = length / length();
        return Vector.of(x * factor, y * factor);
    }

    /**
     * Returns instance with length one an with the same direction.
     *
     * @since 3.23.0
     */
    public Vector normalize() {
        final double factor = 1.0 / length();
        return Vector.of(x * factor, y * factor);
    }

    /**
     * Returns a new {@link Vector} with random direction an the specified length.
     */
    public static Vector random(final double length) {
        return Vector.of(RANDOM.nextDouble(-1, 1), RANDOM.nextDouble(-1, 1)).length(length);
    }

    /**
     * Returns a new {@link Vector} with random direction within the specified length range.
     *
     * @since 3.36.0
     */
    public static Vector random(final double minLength, final double maxLength) {
        final double length = RANDOM.nextDouble(minLength, maxLength);
        return random(length);
    }

    /**
     * Returns the length of the {@link Vector}.
     */
    public double length() {
        if (length < 0) {
            length = Math.sqrt(x * x + y * y);
        }
        return length;
    }

    /**
     * Finds the nearest {@link Vector} in a {@link List} of {@link Vector}s.
     * Returns null if {@link List} is empty.
     */
    public Vector nearestOf(final List<Vector> others) {
        if (others.isEmpty()) {
            return null;
        }
        double minDistance = Double.MAX_VALUE;
        Vector nearest = null;
        for (var other : others) {
            final double distance = distanceSquared(other);
            if (distance < minDistance) {
                nearest = other;
                minDistance = distance;
            }
        }
        return nearest;
    }

    /**
     * Returns new {@link Vector} with same y but new x.
     *
     * @see #replaceY(double)
     * @since 2.12.0
     */
    public Vector replaceX(final double x) {
        return Vector.$(x, y);
    }

    /**
     * Returns new {@link Vector} with same x but new y.
     *
     * @see #replaceX(double)
     * @since 2.12.0
     */
    public Vector replaceY(final double y) {
        return Vector.$(x, y);
    }

    /**
     * Will snap the {@link Vector} to the specified grid size.
     * Will always move the {@link Vector} to the left and up when not already in grid.
     *
     * @since 3.4.0
     */
    public Vector snap(final int gridSize) {
        final double newX = MathUtil.snapToGrid(x, gridSize);
        final double newY = MathUtil.snapToGrid(y, gridSize);
        return new Vector(newX, newY);
    }

    /**
     * Reduces the length by the specified value towards zero.
     *
     * @since 3.7.0
     */
    public Vector reduce(final double value) {
        final double calcLength = length();
        final double change = Math.clamp(value * -1, -length, length);
        return length(calcLength + change);
    }

    /**
     * Limits the length to the specified maximum or leaves {@link Vector} unchanged if the {@link #length()} is
     * already below the specified maximum.
     *
     * @since 3.13.0
     */
    public Vector limit(final double maxLength) {
        return length() > maxLength
            ? length(maxLength)
            : this;
    }

    /**
     * Returns a {@link Vector} whose components are divided by the specified factor.
     *
     * @see #multiply(double)
     * @since 3.27.0
     */
    public Vector divide(final double divisor) {
        return Vector.of(x / divisor, y / divisor);
    }

    /**
     * Calculates the dot product of the two vectors.
     *
     * @see <a href="https://en.wikipedia.org/wiki/Dot_product">Wikipedia on Dot product</a>
     * @see #normalizedDotProduct(Vector)
     * @since 3.27.0
     */
    public double dotProduct(final Vector other) {
        return x() * other.x() + y() * other.y();
    }

    /**
     * Calculates the directional similarity between two normalized vectors.
     * 1.0: Vectors point in the same direction.
     * 0.0: Vectors are orthogonal (90° angle)
     * -1.0: Vectors point in opposite directions.
     *
     * @return a value between -1.0 and 1.0
     * @see #dotProduct(Vector)
     * @since 3.27.0
     */
    public double normalizedDotProduct(final Vector other) {
        return normalize().dotProduct(other.normalize());
    }

    /**
     * Linear interpolates the current {@link Vector} towards the target one.
     *
     * @since 3.32.0
     */
    public Vector lerp(final Vector target, final Percent progress) {
        return Vector.of(
            MathUtil.lerp(x, target.x(), progress),
            MathUtil.lerp(y, target.y(), progress));
    }

    /**
     * Moves the current {@link Vector} towards the target one using the specified step.
     * Will move away when step is negative.
     *
     * @since 3.32.0
     */
    public Vector advance(final Vector target, final double step) {
        if (step == 0) {
            return this;
        }
        final double distance = distance(target);

        if (distance == 0) {
            return this;
        }

        if (step > 0 && step >= distance) {
            return target;
        }

        final double ratio = step / distance;

        return new Vector(
            x + (target.x - x) * ratio,
            y + (target.y - y) * ratio);
    }

    /**
     * Clamps the position of this vector relative to another target vector by a distance.
     */
    public Vector clampDistance(final Vector other, final double distance) {
        Validate.zeroOrPositive(distance, "distance must be positive");
        return isSameAs(other)
            ? addY(-distance)
            : this.add(other.subtract(this).length(distance));
    }
}
