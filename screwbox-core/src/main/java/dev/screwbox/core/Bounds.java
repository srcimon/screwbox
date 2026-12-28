package dev.screwbox.core;

import dev.screwbox.core.graphics.World;
import dev.screwbox.core.utils.Validate;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import static java.util.Objects.isNull;

/**
 * {@link Bounds} represents a square area in the 2d world. It's defined by its
 * {@link Bounds#position()} (center of the area) and its {@link #extents()}
 * (the {@link Vector} from the center to it's lower right corner. The {@link #origin()}
 * defines the upper left corner.
 */
public final class Bounds implements Serializable {

    private static final Random RANDOM = new Random();

    @Serial
    private static final long serialVersionUID = 1L;

    private final Vector position;
    private final Vector origin;
    private final Vector bottomRight;
    private final Vector extents;
    private transient List<Line> borders;

    /**
     * Creates a new {@link Bounds} at the given {@link #position()}.
     *
     * @see #atOrigin
     */
    public static Bounds atPosition(final double x, final double y, final double width, final double height) {
        return new Bounds(x, y, width, height);
    }

    /**
     * Creates a new {@link Bounds} at the given {@link #position()}.
     *
     * @see #atOrigin
     */
    public static Bounds atPosition(final Vector position, final double width, final double height) {
        return new Bounds(position.x(), position.y(), width, height);
    }

    /**
     * Creates a new {@link Bounds} at the given {@link #origin()}.
     *
     * @see #atPosition
     */
    public static Bounds atOrigin(final Vector origin, final double width, final double height) {
        return atOrigin(origin.x(), origin.y(), width, height);
    }

    /**
     * Creates a new {@link Bounds} at the specified {@link #origin()}. Short form of
     * {@link #atOrigin(double, double, double, double)}
     *
     * @see #atPosition
     */
    public static Bounds $$(final double x, final double y, final double width, final double height) {
        return new Bounds(x + (width / 2.0), y + (height / 2.0), width, height);
    }

    /**
     * Creates a new {@link Bounds} at the specified {@link #origin()}.
     *
     * @see #atPosition
     * @see #$$(double, double, double, double)
     */
    public static Bounds atOrigin(final double x, final double y, final double width, final double height) {
        return new Bounds(x + (width / 2.0), y + (height / 2.0), width, height);
    }

    /**
     * Creates a new {@link Bounds} on maximum size and {@link #position()} on the
     * center of the game {@link World}.
     */
    public static Bounds max() {
        return atPosition(Vector.zero(), Double.MAX_VALUE, Double.MAX_VALUE);
    }

    /**
     * Creates a new instance wrapping all specified positions.
     *
     * @since 3.17.0
     */
    public static Bounds around(final List<Vector> positions) {
        Validate.notEmpty(positions, "positions must not be empty");
        final Vector first = positions.getFirst();
        double minX = first.x();
        double maxX = minX;
        double minY = first.y();
        double maxY = minY;
        for (final Vector position : positions) {
            minX = Math.min(minX, position.x());
            maxX = Math.max(maxX, position.x());
            minY = Math.min(minY, position.y());
            maxY = Math.max(maxY, position.y());
        }
        return atOrigin(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Creates a new instance wrapping all the specified line.
     *
     * @since 4.44.0
     */
    public static Bounds around(final Line line) {
        double minX = Math.min(line.start().x(), line.end().x());
        double maxX = Math.max(line.start().x(), line.end().x());
        double minY = Math.min(line.start().y(), line.end().y());
        double maxY = Math.max(line.start().y(), line.end().y());
        return atOrigin(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Checks if the given position is within this {@link Bounds}.
     */
    public boolean contains(final Vector position) {
        return minX() <= position.x() && maxX() >= position.x() && minY() <= position.y() && maxY() >= position.y();
    }

    private Bounds(final double x, final double y, final double width, final double height) {
        Validate.zeroOrPositive(width, "width must no be negative");
        Validate.zeroOrPositive(height, "height must no be negative");
        this.position = Vector.of(x, y);
        this.extents = Vector.of(width / 2.0, height / 2.0);
        this.origin = position.subtract(extents);
        this.bottomRight = position.add(extents);
    }

    private Bounds(final Vector position, final Vector extents) {
        this.position = position;
        this.extents = extents;
        this.origin = position.subtract(extents);
        this.bottomRight = position.add(extents);
    }

    /**
     * Returns a instance of this {@link Bounds} that was moved by the given
     * {@link Vector} to a new position. {@link #width()} and {@link #height()} stay
     * the same.
     *
     * @see #moveBy(double, double)
     * @see #moveTo(Vector)
     */
    public Bounds moveBy(final Vector vector) {
        return moveBy(vector.x(), vector.y());
    }

    /**
     * Returns a instance of this {@link Bounds} that was moved by the given X and Y
     * values to a new position. {@link #width()} and {@link #height()} stay the
     * same.
     *
     * @see #moveBy(Vector)
     * @see #moveTo(Vector)
     */
    public Bounds moveBy(final double x, final double y) {
        return new Bounds(position.add(x, y), extents);
    }

    /**
     * Returns a instance of this {@link Bounds} that was moved to the given
     * {@link #position}. {@link #width()} and {@link #height()} stay the same.
     *
     * @see #moveBy(Vector)
     * @see #moveBy(double, double)
     */
    public Bounds moveTo(final Vector newPosition) {
        return new Bounds(newPosition, extents);
    }

    public Vector origin() {
        return origin;
    }

    /**
     * Returns the size of the {@link Bounds}.
     */
    public Vector size() {
        return Vector.of(width(), height());
    }

    /**
     * Returns a new instance of {@link Bounds} at the same {@link #position()} but
     * with different {@link #size()}. Positive values increase the {@link #size()},
     * negative one decreases the {@link #size()}.
     *
     * @see #scale(double)
     */
    public Bounds expand(final double expansion) {
        return expansion == 0
            ? this
            : resize(width() + expansion, height() + expansion);
    }

    /**
     * Returns a new instance of {@link Bounds} at the same {@link #position()} but
     * with different {@link #size()}.
     *
     * @since 3.20.0
     */
    public Bounds resize(final double width, final double height) {
        return Bounds.atPosition(position, width, height);
    }

    /**
     * Same as {@link #expand(double)} but only inflates the top {@link Line}
     * of the {@link Bounds}.
     */
    public Bounds expandTop(final double value) {
        return Bounds.atOrigin(origin.addY(-value), width(), height() + value);
    }

    /**
     * Checks if this {@link Bounds} touches another {@link Bounds}. Is also
     * {@code true} if it {@link #intersects(Bounds)} the other {@link Bounds}.
     *
     * @see #intersects(Bounds)
     */
    public boolean touches(final Bounds other) {
        return (maxX() + 0.0005) > (other.minX() - 0.0005) &&
               (minX() - 0.0005) < (other.maxX() + 0.0005) &&
               (maxY() + 0.0005) > (other.minY() - 0.0005) &&
               (minY() - 0.0005) < (other.maxY() + 0.0005);
    }

    /**
     * Checks if this {@link Bounds} intersects another {@link Bounds}.
     *
     * @see #touches(Bounds)
     * @see #intersection(Bounds)
     */
    public boolean intersects(final Bounds other) {
        return maxX() > other.minX() && minX() < other.maxX() && maxY() > other.minY() && minY() < other.maxY();
    }

    /**
     * Returns the width of this {@link Bounds}.
     */
    public double width() {
        return extents.x() * 2.0;
    }

    /**
     * Returns the height of this {@link Bounds}.
     */
    public double height() {
        return extents.y() * 2.0;
    }

    /**
     * Calculates the area of overlap between this {@link Bounds} and the other
     * {@link Bounds}.
     */
    public double overlapArea(final Bounds other) {
        final double xOverlap = Math.max(0, Math.min(maxX(), other.maxX()) - Math.max(minX(), other.minX()));
        if (xOverlap == 0) { // tweak performance: must not calculate yOverlap
            return 0;
        }
        final double yOverlap = Math.max(0, Math.min(maxY(), other.maxY()) - Math.max(minY(), other.minY()));
        return xOverlap * yOverlap;
    }

    public Vector extents() {
        return extents;
    }

    public double minX() {
        return origin.x();
    }

    public double maxX() {
        return bottomRight.x();
    }

    public double minY() {
        return origin.y();
    }

    public double maxY() {
        return bottomRight.y();
    }

    @Override
    public String toString() {
        return "Bounds [x=" + minX() + ", y=" + minY() + ", width=" + width() + ", height=" + height() + "]";
    }

    public Vector position() {
        return position;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((position == null) ? 0 : position.hashCode());
        return prime * result + ((extents == null) ? 0 : extents.hashCode());
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        final Bounds other = (Bounds) obj;
        return Objects.equals(extents, other.extents) && Objects.equals(position, other.position);
    }

    public Vector bottomLeft() {
        return Vector.of(minX(), maxY());
    }

    public Vector bottomRight() {
        return bottomRight;
    }

    public Vector topRight() {
        return Vector.of(maxX(), minY());
    }

    /**
     * Returns the intersection area between this {@link Bounds} and the other
     * {@link Bounds}. Returns {@link Optional#empty()} if there is no intersection
     * between both {@link Bounds}.
     *
     * @see #intersects(Bounds)
     */
    public Optional<Bounds> intersection(final Bounds other) {
        final var newMinX = Math.max(minX(), other.minX());
        final var newMaxX = Math.min(maxX(), other.maxX());
        if (newMaxX - newMinX <= 0) {
            return Optional.empty();
        }

        final var newMinY = Math.max(minY(), other.minY());
        final var newMaxY = Math.min(maxY(), other.maxY());

        if (newMaxY - newMinY <= 0) {
            return Optional.empty();
        }

        return Optional.of(Bounds.atOrigin(newMinX, newMinY, newMaxX - newMinX, newMaxY - newMinY));
    }

    /**
     * Returns only the {@link Bounds} that intersect this {@link Bounds}.
     */
    public List<Bounds> allIntersecting(final List<Bounds> others) {
        final List<Bounds> intersecting = new ArrayList<>();
        for (final var other : others) {
            if (intersects(other)) {
                intersecting.add(other);
            }
        }
        return intersecting;
    }

    /**
     * Returns {@code true} if the other {@link Bounds} is contained by this instance.
     */
    public boolean contains(final Bounds other) {
        return maxX() >= other.maxX() && minX() <= other.minX() && maxY() >= other.maxY() && minY() <= other.minY();
    }

    /**
     * Will snap the {@link Bounds} to the specified grid size.
     * Will always move the {@link Bounds} to the left and up when not already in grid.
     *
     * @since 3.4.0
     */
    public Bounds snap(final int gridSize) {
        return Bounds.atOrigin(origin.snap(gridSize), width(), height());
    }

    /**
     * Will snap the {@link Bounds} to the specified grid size. Will also expand the size to match the containing
     * grid cells.
     *
     * @since 3.12.0
     */
    public Bounds snapExpand(final int gridSize) {
        final var snappedOrigin = origin.snap(gridSize);
        final var snappedWidth = Math.ceilDiv((int) maxX(), gridSize) * (double) gridSize - snappedOrigin.x();
        final var snappedHeight = Math.ceilDiv((int) maxY(), gridSize) * (double) gridSize - snappedOrigin.y();
        return Bounds.atOrigin(snappedOrigin, snappedWidth, snappedHeight);
    }

    /**
     * Returns the four corners of the {@link Bounds}.
     *
     * @since 3.26.0
     */
    public List<Vector> corners() {
        return List.of(origin, topRight(), bottomRight(), bottomLeft());
    }

    /**
     * Returns all four borders fo the {@link Bounds}.
     *
     * @since 3.26.0
     */
    public List<Line> borders() {
        if (isNull(borders)) {
            borders = List.of(
                Line.between(origin(), topRight()),
                Line.between(topRight(), bottomRight()),
                Line.between(bottomRight(), bottomLeft()),
                Line.between(bottomLeft(), origin()));
        }
        return borders;
    }

    /**
     * Returns the closest point within the {@link Bounds} to the specified point.
     *
     * @since 3.27.0
     */
    public Vector clamp(final Vector position) {
        double closestX = Math.clamp(position.x(), minX(), maxX());
        double closestY = Math.clamp(position.y(), minY(), maxY());
        return Vector.of(closestX, closestY);
    }

    /**
     * Returns a scaled instance of the {@link Bounds}.
     *
     * @see #resize(double, double)
     * @see #expand(double)
     * @since 3.27.0
     */
    public Bounds scale(final double scale) {
        return scale == 1.0
            ? this
            : resize(width() * scale, height() * scale);
    }

    /**
     * Tries to merge both {@link Bounds} to a single new {@link Bounds}. Will be empty when {@link Bounds} do not
     * align.
     *
     * @since 3.35.0
     */
    public Optional<Bounds> tryMerge(final Bounds other) {
        final boolean sameVerticalLevel = other.height() == height() && other.maxY() == maxY();
        if (sameVerticalLevel) {
            final boolean horizontallyTouchingOrOverlapping = other.maxX() >= minX() && other.minX() <= maxX();
            if (horizontallyTouchingOrOverlapping) {
                final double mergedMinX = Math.min(minX(), other.minX());
                final double mergedMaxX = Math.max(maxX(), other.maxX());
                return Optional.of(Bounds.atOrigin(
                    mergedMinX,
                    other.minY(),
                    mergedMaxX - mergedMinX,
                    other.height()));
            }
        } else {
            final boolean sameHorizontalLevel = other.width() == width() && other.maxX() == maxX();
            final boolean verticallyTouchingOrOverlapping = other.maxY() >= minY() && other.minY() <= maxY();
            if (sameHorizontalLevel && verticallyTouchingOrOverlapping) {
                final double mergedMinY = Math.min(minY(), other.minY());
                final double mergedMaxY = Math.max(maxY(), other.maxY());
                return Optional.of(Bounds.atOrigin(
                    other.minX(),
                    mergedMinY,
                    other.width(),
                    mergedMaxY - mergedMinY));
            }
        }
        return Optional.empty();
    }

    /**
     * Returns a random position within the {@link Bounds}.
     *
     * @since 3.41.0
     */
    public Vector randomPosition() {
        return Vector.of(RANDOM.nextDouble(minX(), maxX()), RANDOM.nextDouble(minY(), maxY()));
    }
}