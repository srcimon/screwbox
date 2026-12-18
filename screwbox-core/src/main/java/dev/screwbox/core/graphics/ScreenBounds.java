package dev.screwbox.core.graphics;

import dev.screwbox.core.utils.Validate;

import java.util.List;

/**
 * Defines the area on the {@link Screen}.
 */
public record ScreenBounds(Offset offset, Size size) implements Sizeable {

    /**
     * Creates a new instance at {@link Offset#origin()}.
     */
    public ScreenBounds(final Size size) {
        this(Offset.origin(), size);
    }

    /**
     * Creates a new instance.
     */
    public ScreenBounds(final int x, final int y, final int width, final int height) {
        this(Offset.at(x, y), Size.of(width, height));
    }

    /**
     * Creates a new instance around the containing all specified positions.
     *
     * @see #definedBy(Offset, Offset)
     */
    public static ScreenBounds around(final List<Offset> positions) {
        Validate.notEmpty(positions, "positions must not be empty");
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (final var position : positions) {
            minX = Math.min(minX, position.x());
            maxX = Math.max(maxX, position.x());
            minY = Math.min(minY, position.y());
            maxY = Math.max(maxY, position.y());
        }
        return new ScreenBounds(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Creates a new instance around the two specified positions.
     *
     * @see #around(List)
     */
    public static ScreenBounds definedBy(final Offset first, final Offset second) {
        final int minX = Math.min(first.x(), second.x());
        final int minY = Math.min(first.y(), second.y());
        final int maxX = Math.max(first.x(), second.x());
        final int maxY = Math.max(first.y(), second.y());
        return new ScreenBounds(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Returns the center {@link Offset}.
     */
    @Override
    public Offset center() {
        final int x = offset.x() + size.width() / 2;
        final int y = offset.y() + size.height() / 2;
        return Offset.at(x, y);
    }

    /**
     * Returns {@code true} if the specified {@link Offset} is within the
     * {@link ScreenBounds}.
     *
     * @param other the {@link Offset} that is checked
     * @return {@code true} if the {@link Offset} is within
     */
    public boolean contains(final Offset other) {
        return offset.x() <= other.x()
               && offset.x() + width() >= other.x()
               && offset.y() <= other.y()
               && offset.y() + height() >= other.y();
    }

    /**
     * Returns {@code true} if specified other {@link ScreenBounds} intersects this.
     */
    public boolean intersects(final ScreenBounds other) {
        return offset.x() + size.width() > other.offset().x()
               && offset.x() < other.offset().x() + other.width()
               && offset.y() + size.height() > other.offset().y()
               && offset.y() < other.offset().y() + other.height();
    }

    /**
     * Will snap the {@link ScreenBounds} to the specified grid size.
     * Will always move the {@link ScreenBounds} to the left and up when not already in grid.
     *
     * @since 3.4.0
     */
    public ScreenBounds snap(final int gridSize) {
        return new ScreenBounds(offset.snap(gridSize), size);
    }

    /**
     * Returns x of {@link #offset()}.
     *
     * @since 3.9.0
     */
    public int x() {
        return offset.x();
    }

    /**
     * Returns maximum x position within the bounds.
     *
     * @since 3.9.0
     */
    public int maxX() {
        return x() + width();
    }

    /**
     * Returns y of {@link #offset()}.
     *
     * @since 3.9.0
     */
    public int y() {
        return offset.y();
    }

    /**
     * Returns maximum y position within the bounds.
     *
     * @since 3.9.0
     */
    public int maxY() {
        return y() + height();
    }

    /**
     * Expands the {@link #size()} of the bounds by the specified value.
     *
     * @since 3.10.0
     */
    public ScreenBounds expand(final int expansion) {
        return new ScreenBounds(x() - expansion / 2, y() - expansion / 2, width() + expansion, height() + expansion);
    }

    /**
     * Returns a new instance with modified {@link #offset()}.
     *
     * @since 3.21.1
     */
    public ScreenBounds move(final int x, final int y) {
        return x == 0 && y == 0
            ? this
            : new ScreenBounds(x() + x, y() + y, width(), height());
    }

    /**
     * Returns the bottom left cornor of the bounds.
     *
     * @since 3.44.0
     */
    public Offset bottomLeft() {
        return Offset.at(0, height());
    }

    /**
     * Returns the bottom right cornor of the bounds.
     *
     * @since 3.44.0
     */
    public Offset bottomRight() {
        return Offset.at(width(), height());
    }

    /**
     * Returns the top right cornor of the bounds.
     *
     * @since 3.44.0
     */
    public Offset topRight() {
        return Offset.at(width(), 0);
    }
}
