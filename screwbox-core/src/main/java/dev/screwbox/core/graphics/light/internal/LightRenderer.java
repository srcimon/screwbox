package dev.screwbox.core.graphics.light.internal;

import dev.screwbox.core.Angle;
import dev.screwbox.core.Bounds;
import dev.screwbox.core.Duration;
import dev.screwbox.core.Line;
import dev.screwbox.core.Percent;
import dev.screwbox.core.Polygon;
import dev.screwbox.core.Time;
import dev.screwbox.core.Vector;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.graphics.Canvas;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.GraphicsConfiguration;
import dev.screwbox.core.graphics.LensFlare;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.ScreenBounds;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.Viewport;
import dev.screwbox.core.graphics.light.ShadowOptions;
import dev.screwbox.core.graphics.options.OvalDrawOptions;
import dev.screwbox.core.graphics.options.RectangleDrawOptions;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

import static java.util.Objects.nonNull;

class LightRenderer {

    private final List<Runnable> postDrawingTasks = new ArrayList<>();
    private final ExecutorService executor;
    private final LightPhysics lightPhysics;
    private final Consumer<BufferedImage> postFilter;
    private final GraphicsConfiguration configuration;
    private Viewport viewport;
    private final Lightmap lightmap;

    private final List<Runnable> tasks = new ArrayList<>();


    LightRenderer(final LightPhysics lightPhysics,
                  final ExecutorService executor,
                  final Viewport viewport,
                  final GraphicsConfiguration configuration,
                  final Lightmap lightmap,
                  final Consumer<BufferedImage> postFilter) {
        this.executor = executor;
        this.lightPhysics = lightPhysics;
        this.viewport = viewport;
        this.postFilter = postFilter;
        this.configuration = configuration;
        this.lightmap = lightmap;
    }

    public int scale() {
        return lightmap.scale();
    }

    public void addBackdropOccluder(final Polygon occluder, final ShadowOptions options) {
        final var shadowArea = mapToLightMap(occluder.definitionNotes());
        final var occluderArea = options.offset().isZero() ? shadowArea : mapToLightMap(occluder.move(options.offset()).definitionNotes());
        final var box = shadowArea.getBounds();
        lightmap.addBackdropOccluder(new Lightmap.BackdropOccluder(box, shadowArea, occluderArea, options));
    }

    public void addOrthographicWall(final Bounds bounds) {
        if (isVisible(bounds)) {
            final ScreenBounds screenBounds = viewport.toCanvasPixelperfect(bounds);
            lightmap.addOrthographicWall(screenBounds);
        }
    }

    public void addConeLight(final Vector position, final Angle direction, final Angle cone, final double radius, final Color color) {
        final double minRotation = direction.degrees() - cone.degrees() / 2.0;
        final double maxRotation = direction.degrees() + cone.degrees() / 2.0;
        addPointLight(position, radius, color, minRotation, maxRotation);
    }

    public void addPointLight(final Vector position, final double radius, final Color color) {
        addPointLight(position, radius, color, 0, 360);
    }

    private void addPointLight(final Vector position, final double radius, final Color color, final double minAngle, final double maxAngle) {
        final Bounds lightBox = createLightbox(position, radius);
        if (isVisible(lightBox)) {
            tasks.add(() -> {
                if (!lightPhysics.isOccluded(position)) {
                    final Offset offset = viewport.toCanvasPixelperfect(position);
                    final List<Vector> worldArea = lightPhysics.calculateArea(lightBox, minAngle, maxAngle);
                    final var area = mapToLightMap(worldArea);
                    final int screenRadius = viewport.toCanvas(radius);
                    lightmap.addPointLight(new Lightmap.PointLight(offset, screenRadius, area, color));
                    if (configuration.isIndirectLightEnabled()) {
                        addIndirectLight(lightBox, color.opacity(), minAngle, maxAngle);
                    }
                }
            });
        }
    }

    private void addIndirectLight(final Bounds lightBox, final Percent opacity, final double minAngle, final double maxAngle) {
        final var indirectLights = lightPhysics.calculateIndirectLights(lightBox, minAngle, maxAngle);
        final var screenBox = viewport.toCanvasPixelperfect(lightBox);
        final List<Lightmap.LightRay> rays = new ArrayList<>();
        for (final var indirectLight : indirectLights) {
            final Offset start = viewport.toCanvasPixelperfect(indirectLight.ray().start());
            final Offset end = viewport.toCanvasPixelperfect(indirectLight.ray().end());

            final Color startColor = Color.BLACK.opacity(opacity.value() * indirectLight.startStrength().value());
            final Color endColor = Color.BLACK.opacity(opacity.value() * indirectLight.endStrength().value());
            rays.add(new Lightmap.LightRay(start, end, startColor, endColor));
        }
        lightmap.addIndirectLightSource(new Lightmap.IndirectLightSource(screenBox, rays));
    }

    public void addDirectionalLight(final Line source, final double distance, final Color color) {
        final var lightBox = new DirectionalLightBox(source, distance);
        if (lightBox.intersects(viewport.visibleArea())) {
            tasks.add(() -> {
                if (!lightPhysics.isOccluded(source)) {
                    final var start = viewport.toCanvas(source.center());
                    final var end = viewport.toCanvas(Angle.of(source).addDegrees(270).rotateAroundCenter(source.center(), source.center().addY(distance)));
                    final List<Vector> worldArea = lightPhysics.calculateArea(lightBox);
                    final var area = mapToLightMap(worldArea);
                    lightmap.addDirectionalLight(new Lightmap.DirectionalLight(start, end, area, color));
                }
            });
        }
    }

    public void addSpotLight(final Vector position, final double radius, final Color color) {
        tasks.add(() -> {
            final Offset offset = viewport.toCanvasPixelperfect(position);
            final Bounds lightBox = createLightbox(position, radius);
            if (isVisible(lightBox)) {
                final int distance = viewport.toCanvas(radius);
                lightmap.addSpotlight(new Lightmap.SpotLight(offset, distance, color));
            }
        });
    }

    public Canvas canvas() {
        return viewport.canvas();
    }

    public void addGlow(final Vector position, final double radius, final Color color, final LensFlare lensFlare) {
        final Bounds lightBox = createLightbox(position, radius);
        if (isVisible(lightBox)) {
            postDrawingTasks.add(() -> {
                if (!lightPhysics.isOccluded(position)) {
                    final OvalDrawOptions options = OvalDrawOptions.fading(color);
                    final Offset canvasPosition = viewport.toCanvas(position);
                    final int canvasRadius = viewport.toCanvas(radius);
                    canvas().drawCircle(canvasPosition, canvasRadius, options);
                    if (configuration.isLensFlareEnabled() && nonNull(lensFlare) && viewport.visibleArea().contains(position)) {
                        lensFlare.render(position, radius, color, viewport);
                    }
                }
            });
        }
    }

    public void addGlow(final Bounds bounds, final double radius, final Color color, final LensFlare lensFlare) {
        final var lightBox = bounds.expand(radius);
        if (isVisible(lightBox)) {
            final var options = RectangleDrawOptions.fading(color).curveRadius(viewport.toCanvas(radius));
            postDrawingTasks.add(() -> canvas().drawRectangle(viewport.toCanvas(lightBox), options));
            viewport.visibleArea().intersection(bounds).ifPresent(intersection -> {
                if (configuration.isLensFlareEnabled() && nonNull(lensFlare)) {
                    postDrawingTasks.add(() -> lensFlare.render(intersection, radius, color, viewport));
                }
            });
        }
    }

    public void renderGlows() {
        for (final var drawingTask : postDrawingTasks) {
            drawingTask.run();
        }
    }

    public Asset<Sprite> renderLight() {
        final var asset = Asset.asset(() -> {
            Time t = Time.now();
            for (final var task : tasks) {
                task.run();
            }
            System.out.println(Duration.since(t).nanos());
            final BufferedImage image = lightmap.createImage();
            postFilter.accept(image);
            return Sprite.fromImage(image);
        });
        executor.submit(asset::load);
        return asset;
    }

    public void addAreaLight(final Bounds area, final Color color, final double curveRadius, final boolean isFadeout) {
        final Bounds lightBox = isFadeout ? area.expand(curveRadius) : area;
        if (isVisible(lightBox)) {
            final ScreenBounds bounds = viewport.toCanvasPixelperfect(area);
            lightmap.addAreaLight(bounds, color, viewport.toCanvas(curveRadius), isFadeout);
        }
    }

    public void addConeGlow(final Vector position, final Angle direction, final Angle cone, final double radius, final Color color) {
        final Bounds lightBox = createLightbox(position, radius);
        if (isVisible(lightBox)) {
            final double minRotation = direction.degrees() - cone.degrees() / 2.0;
            final OvalDrawOptions options = OvalDrawOptions.fading(color).startAngle(Angle.degrees(minRotation)).arcAngle(cone);
            postDrawingTasks.add(() -> {
                if (!lightPhysics.isOccluded(position)) {
                    canvas().drawCircle(viewport.toCanvas(position), viewport.toCanvas(radius), options);
                }
            });
        }
    }

    private boolean isVisible(final Bounds lightBox) {
        return viewport.visibleArea().intersects(lightBox);
    }

    private java.awt.Polygon mapToLightMap(final List<Vector> worldArea) {
        final var area = new java.awt.Polygon();
        for (final var vector : worldArea) {
            final var offset = viewport.toCanvasPixelperfect(vector);
            area.addPoint(offset.x() / lightmap.scale(), offset.y() / lightmap.scale());
        }
        return area;
    }

    private static Bounds createLightbox(final Vector position, final double radius) {
        return Bounds.atPosition(position, radius * 2, radius * 2);
    }

    public void updateViewport(final Viewport viewport) {
        this.viewport = viewport;
    }

    public Viewport viewport() {
        return viewport;
    }
}
