package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Vector;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.ScreenBounds;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.Viewport;
import dev.screwbox.core.utils.Pixelperfect;

public record DefaultViewport(DefaultCanvas canvas, DefaultCamera camera) implements Viewport {

    private static final int PIXELPERFECT_ZOOM = 16;

    public void updateClip(final ScreenBounds clip) {
        this.canvas.updateClip(clip);
    }

    @Override
    public Offset toCanvas(final Vector position) {
        final double x = (position.x() - camera.focus().x()) * camera.zoom() + (canvas.width() / 2.0);
        final double y = (position.y() - camera.focus().y()) * camera.zoom() + (canvas.height() / 2.0);
        return Offset.at(x, y);
    }

    static int max=0;
    @Override
    public Offset pixelperfectOffset() {
        final var perfectFocus = pixelPerfectFocus();

        final var delta = camera.focus().subtract(perfectFocus);
        Offset at = Offset.at(-delta.x() * camera.zoom(), -delta.y() * camera.zoom());
        if(at.x()<max) {
            max = at.x();
            System.out.println(max);
        }
        if(at.y()<max) {
            max = at.y();
            System.out.println(max);
        }
        return at;
    }

    @Override
    public Offset toCanvasPixelperfect(final Vector position) {
        final var perfectFocus = pixelPerfectFocus();
        final double x = (position.x() - perfectFocus.x()) * camera.zoom() + (canvas.width() / 2.0);
        final double y = (position.y() - perfectFocus.y()) * camera.zoom() + (canvas.height() / 2.0);
        return Offset.at(x, y);
    }

    private Vector pixelPerfectFocus() {
        return Pixelperfect.zoomedVector(camera.focus(), PIXELPERFECT_ZOOM);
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
