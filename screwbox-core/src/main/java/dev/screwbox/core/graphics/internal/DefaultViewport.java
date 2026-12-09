package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.ScreenBounds;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.Viewport;

import static java.lang.Math.floor;

public record DefaultViewport(DefaultCanvas canvas, DefaultCamera camera) implements Viewport {

    public void updateClip(final ScreenBounds clip) {
        this.canvas.updateClip(clip);
    }

    private static final double ART_PIXEL_SCALE = 8.0;

    @Override
    public Offset toCanvas(final Vector position) {
        final double x = (position.x() - camera.focus().x()) * camera.zoom() + (canvas.width() / 2.0);
        final double y = (position.y() - camera.focus().y()) * camera.zoom() + (canvas.height() / 2.0);
        return Offset.at(x, y);
    }

    // Rastet auf das 4-Pixel-Raster ein, ohne die Skalierung selbst zu verändern
    public static double snapToArtPixel(final double value, final double zoom) {
        final double artZoom = zoom / ART_PIXEL_SCALE;
        return Math.floor(value * artZoom) / artZoom;
    }

    @Override
    public Offset pixeperfectCorrect() {
        final double snappedX = snapToArtPixel(camera.focus().x(), camera.zoom());
        final double snappedY = snapToArtPixel(camera.focus().y(), camera.zoom());

        final double dx = camera.focus().x() - snappedX;
        final double dy = camera.focus().y() - snappedY;

        // Rest-Versatz in normalen Bildschirm-Pixeln (0 bis < 4 Pixel)
        return Offset.at(-dx * camera.zoom(), -dy * camera.zoom());
    }

    @Override
    public Offset toCanvasPixelperfect(final Vector position) {
        final double snappedFocusX = snapToArtPixel(camera.focus().x(), camera.zoom());
        final double snappedFocusY = snapToArtPixel(camera.focus().y(), camera.zoom());

        // Keine zusätzliche Skalierung – nur das gerastete Fokus-Zentrum
        final double x = (position.x() - snappedFocusX) * camera.zoom() + (canvas.width() / 2.0);
        final double y = (position.y() - snappedFocusY) * camera.zoom() + (canvas.height() / 2.0);
        return Offset.at(x, y);
    }

    @Override
    public ScreenBounds toCanvasPixelperfect(Bounds bounds) {
        final var offset = toCanvasPixelperfect(bounds.origin());
        final var size = toDimension(bounds.size());
        return new ScreenBounds(offset, size);
    }

    @Override
    public Bounds visibleArea() {
        return Bounds.atPosition(camera.focus(),
            canvas.width() / camera.zoom(),
            canvas.height() / camera.zoom());
    }

    @Override
    public Vector toWorld(final Offset offset) {
        final double x = (offset.x() - canvas.width() / 2.0) / camera.zoom() + camera.focus().x();
        final double y = (offset.y() - canvas.height() / 2.0) / camera.zoom() + camera.focus().y();

        return Vector.of(x, y);
    }

    @Override
    public ScreenBounds toCanvas(final Bounds bounds) {
        final var offset = toCanvas(bounds.origin());
        final var size = toDimension(bounds.size());
        return new ScreenBounds(offset, size);
    }

    @Override
    public int toCanvas(final double distance) {
        return (int) Math.round(distance * camera.zoom());
    }

    @Override
    public ScreenBounds toCanvas(final Bounds bounds, final double parallaxX, final double parallaxY) {
        final var position = bounds.origin();
        final var offset = Offset.at(
            (position.x() - parallaxX * camera.focus().x()) * camera.zoom() + (canvas.width() / 2.0),
            (position.y() - parallaxY * camera.focus().y()) * camera.zoom() + (canvas.height() / 2.0));
        final var size = toDimension(bounds.size());
        return new ScreenBounds(offset, size);
    }

    private Size toDimension(final Vector size) {
        return Size.of(toCanvas(size.x()), toCanvas(size.y()));
    }
}
