package dev.screwbox.core.graphics;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;

/**
 * Combines a {@link Camera} with a {@link Canvas} and translates coordinates and distances between both of them.
 */
public interface Viewport {

    /**
     * Returns the {@link Offset} on the viewport of the specified {@link Vector} in the {@link World}.
     *
     * @param position the position that will be translated
     * @return the {@link Offset} on the viewport
     */
    Offset toCanvas(Vector position);

    /**
     * Returns the pixelperfect {@link Offset} for projections that were created using {@link #toCanvasPixelperfect(Bounds)} or {@link #toCanvasPixelperfect(Vector)}.
     *
     * @since 4.42.0
     */
    Offset pixelperfectOffset();

    /**
     * Returns the {@link Offset} on the viewport of the specified {@link Vector} in the {@link World}.
     * Snaps the {@link Offset} pixel perfect. Results should be drawn using {@link #pixelperfectOffset()}.
     * Only usefull in edge cases where drawing a larger image with custom projections like a light map.
     * Should be avoided otherwise
     *
     * @since 4.42.0
     */
    Offset toCanvasPixelperfect(Vector position);

    /**
     * Returns the {@link ScreenBounds} on the viewport of the specified {@link Bounds} in the {@link World}.
     * Snaps the {@link ScreenBounds} pixel perfect. Results should be drawn using {@link #pixelperfectOffset()}.
     * Only usefull in edge cases where drawing a larger image with custom projections like a light map.
     * Should be avoided otherwise
     *
     * @since 4.42.0
     */
    ScreenBounds toCanvasPixelperfect(Bounds bounds);

    /**
     * Returns the area in the {@link World} currently visible on the {@link Canvas}.
     */
    Bounds visibleArea();

    /**
     * Returns the position of the specified {@link Offset} in the {@link World}.
     */
    Vector toWorld(Offset offset);

    /**
     * Returns the {@link ScreenBounds} of the {@link Bounds} in the {@link World}.
     */
    ScreenBounds toCanvas(Bounds bounds);

    /**
     * Translates a distance in the {@link World} to a distance on the {@link Canvas}.
     *
     * @param distance distance in the {@link World}
     * @return distance on the {@link Canvas}
     */
    int toCanvas(double distance);

    /**
     * Reruns the corresponding {@link ScreenBounds} of the specified {@link Bounds} using a parallax-effect.
     */
    ScreenBounds toCanvas(Bounds bounds, double parallaxX, double parallaxY);

    /**
     * Returns the {@link Camera} associated with the {@link Viewport}.
     */
    Camera camera();

    /**
     * Returns the {@link Canvas} associated withe the {@link Viewport}.
     */
    Canvas canvas();
}
