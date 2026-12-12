package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Bounds;
import dev.screwbox.core.Time;
import dev.screwbox.core.Vector;
import dev.screwbox.core.graphics.Camera;
import dev.screwbox.core.graphics.Canvas;
import dev.screwbox.core.graphics.options.CameraShakeOptions;
import dev.screwbox.core.loop.internal.Updatable;
import dev.screwbox.core.utils.Pixelperfect;
import dev.screwbox.core.utils.Validate;

import java.util.Objects;
import java.util.Optional;

import static dev.screwbox.core.Vector.$;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Objects.requireNonNull;

public class DefaultCamera implements Camera, Updatable {

    private final Canvas canvas;
    private Vector shake = Vector.zero();
    private Vector position = Vector.zero();
    private Vector focus = Vector.zero();
    private double zoom = 1;
    private double requestedZoom = zoom;
    private double minZoom = 1;
    private double maxZoom = 5;
    private Angle swing = Angle.none();
    private ActiveCameraShake activeShake;
    private Double pixelSnap;

    public DefaultCamera(final Canvas canvas) {
        this.canvas = canvas;
    }

    @Override
    public Camera setPosition(final Vector position) {
        this.position = requireNonNull(position, "position must not be null");
        updateFocus();
        return this;
    }

    @Override
    public Vector position() {
        return position;
    }

    @Override
    public Vector focus() {
        return focus;
    }

    @Override
    public Camera setZoomRestriction(final double min, final double max) {
        Validate.zeroOrPositive(min, "minimum must be positive");
        Validate.isTrue(min <= max, "max zoom must not be lower than min zoom");
        this.minZoom = min;
        this.maxZoom = max;
        return this;
    }

    @Override
    public double setZoom(final double zoom) {
        this.requestedZoom = Math.clamp(zoom, minZoom, maxZoom);
        this.zoom = Pixelperfect.value(requestedZoom);
        return this.zoom;
    }

    @Override
    public Vector moveWithinVisualBounds(final Vector delta, final Bounds bounds) {
        final Bounds visibleArea = visibleArea();
        final var legalPositionArea = Bounds.atPosition(bounds.position(),
            Math.max(1, bounds.width() - visibleArea.width()),
            Math.max(1, bounds.height() - visibleArea.height()));

        final double movementX = Math.clamp(delta.x(), legalPositionArea.minX() - position().x(), legalPositionArea.maxX() - position().x());

        final double movementY = Math.clamp(delta.y(), legalPositionArea.minY() - position().y(), legalPositionArea.maxY() - position().y());

        move($(movementX, movementY));
        return position();
    }

    private Bounds visibleArea() {
        return Bounds.atPosition(focus(),
            canvas.width() / zoom(),
            canvas.height() / zoom());
    }

    @Override
    public double changeZoomBy(final double delta) {
        return setZoom(requestedZoom + delta);
    }

    @Override
    public Camera shake(final CameraShakeOptions options) {
        activeShake = new ActiveCameraShake(options);
        return this;
    }

    @Override
    public Camera stopShaking() {
        activeShake = null;
        return this;
    }

    @Override
    public boolean isShaking() {
        return nonNull(activeShake);
    }

    @Override
    public double zoom() {
        return zoom;
    }

    @Override
    public double minZoom() {
        return minZoom;
    }

    @Override
    public double maxZoom() {
        return maxZoom;
    }

    @Override
    public Angle swing() {
        return swing;
    }

    @Override
    public void update() {
        final Time now = Time.now();
        if (nonNull(activeShake)) {
            shake = activeShake.calculateDistortion(now, zoom);
            swing = activeShake.calculateSwing(now);
            if (activeShake.hasEnded(now)) {
                activeShake = null;
            }
        } else {
            shake = Vector.zero();
            swing = Angle.none();
        }
        updateFocus();
    }

    private void updateFocus() {
        final var notPerfectFocus = this.position.add(shake);
        setFocus(isNull(pixelSnap)
            ? Pixelperfect.vector(notPerfectFocus)
            : Pixelperfect.zoomedVector(notPerfectFocus, 16.0 / pixelSnap));
        //TODO add option to enforce pixelperfect camera!
    }

    @Override
    public Camera enablePixelSnapping(final double pixelSnap) {
        this.pixelSnap = Objects.requireNonNull(pixelSnap, "pixel snap must not be null");
        return this;
    }

    @Override
    public Optional<Double> pixelSnap() {
        return Optional.ofNullable(pixelSnap);
    }

    @Override
    public Camera disablePixelSnapping() {
        this.pixelSnap = null;
        return this;
    }

    public void setFocus(final Vector focus) {
        this.focus = focus;
    }

}
