package dev.screwbox.core.graphics.light.internal;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Percent;
import dev.screwbox.core.Time;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.GraphicsConfiguration;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.ScreenBounds;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.internal.AwtMapper;
import dev.screwbox.core.graphics.internal.ImageOperations;
import dev.screwbox.core.graphics.internal.renderer.DefaultRenderer;
import dev.screwbox.core.graphics.light.ShadowOptions;
import dev.screwbox.core.graphics.options.RectangleDrawOptions;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.GeneralPath;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.nonNull;

final class Lightmap {

    record AreaLight(ScreenBounds bounds, Color color, double curveRadius, boolean isFadeout) {
    }

    record PointLight(Offset position, int radius, Polygon area, Color color) {
    }

    record SpotLight(Offset position, int radius, Color color) {
    }

    public record DirectionalLight(Offset start, Offset end, Polygon area, Color color) {
    }

    public record BackdropOccluder(Rectangle box, Polygon area, Polygon occluderArea, ShadowOptions options) {

    }

    public record IndirectLightSource(ScreenBounds box, List<LightRay> rays) {

    }

    public record LightRay(Offset start, Offset end, Color startColor, Color endColor) {

    }

    private static final int PIXELPERFECT_COMPENSATION = 16;
    private static final Composite LIGHTMAP_BLEND_COMPOSITE = new LightmapBlendComposite(Percent.max());
    private static final java.awt.Color FADE_TO_COLOR = AwtMapper.toAwtColor(Color.TRANSPARENT);
    private final BufferedImage image;
    private final Graphics2D graphics;
    private final int scale;
    private final float[] fractions;
    private final List<PointLight> pointLights = new ArrayList<>();
    private final List<SpotLight> spotLights = new ArrayList<>();
    private final List<AreaLight> areaLights = new ArrayList<>();
    private final List<DirectionalLight> directionalLights = new ArrayList<>();
    private final List<ScreenBounds> orthographicWalls = new ArrayList<>();
    private final List<BackdropOccluder> backdropOccluders = new ArrayList<>();
    private final List<IndirectLightSource> indirectLightSources = new ArrayList<>();
    private final BasicStroke indirectLightSourceStroke;

    public void addIndirectLightSource(final IndirectLightSource indirectLightSource) {
        this.indirectLightSources.add(indirectLightSource);
    }

    public Lightmap(final Size size, final int scale, final GraphicsConfiguration configuration) {
        this.image = ImageOperations.createImage(
            Math.max(1, size.width() / scale) + PIXELPERFECT_COMPENSATION,
            Math.max(1, size.height() / scale) + PIXELPERFECT_COMPENSATION);
        this.scale = scale;
        this.graphics = image.createGraphics();
        ImageOperations.applyHighPerformanceRenderingHints(this.graphics);
        this.graphics.setBackground(FADE_TO_COLOR);
        final double value = configuration.lightFalloff().invert().value();
        this.indirectLightSourceStroke = new BasicStroke(configuration.indirectLightDiameter() / scale, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        final float falloffValue = (float) Math.clamp(value, 0.1f, 0.99f);
        this.fractions = new float[]{falloffValue, 1f};
    }

    public void addBackdropOccluder(final BackdropOccluder backdropOccluder) {
        backdropOccluders.add(backdropOccluder);
    }

    public void addDirectionalLight(final DirectionalLight directionalLight) {
        directionalLights.add(directionalLight);
    }

    public void addOrthographicWall(final ScreenBounds screenBounds) {
        orthographicWalls.add(screenBounds);
    }

    public void addAreaLight(final ScreenBounds bounds, final Color color, final double curveRadius, final boolean isFadeout) {
        areaLights.add(new AreaLight(bounds, color, curveRadius, isFadeout));
    }

    public void addPointLight(final PointLight pointLight) {
        pointLights.add(pointLight);
    }

    public void addSpotlight(final SpotLight spotLight) {
        spotLights.add(spotLight);
    }

    public int scale() {
        return scale;
    }

    public BufferedImage createImage() {
       // Time t = Time.now();
        var exlusiveArea = createExlusiveArea();
        for (final var pointLight : pointLights) {
            renderPointLight(pointLight, exlusiveArea);
        }
        for (final var orthographicWall : orthographicWalls) {
            renderOrthographicWall(orthographicWall);
        }
        for (final var spotLight : spotLights) {
            renderSpotlight(spotLight);
        }
        for (final var directionalLight : directionalLights) {
            renderDirectionalLight(directionalLight);
        }
        for (final var areaLight : areaLights) {
            renderAreaLight(areaLight);
        }
        for (final var indirectLightSource : indirectLightSources) {
            renderIndirectLightSource(indirectLightSource);
        }
        graphics.dispose();
        ImageOperations.invertOpacity(image, true);
   //     System.out.println(Duration.since(t).nanos());
        return image;
    }

    private Area createExlusiveArea() {
        if(orthographicWalls.isEmpty()) {
            return null;
        }
        var exlusiveArea = new Area(new Rectangle(0, 0, image.getWidth(), image.getHeight()));
        for (final var wall : orthographicWalls) {
            // Convert ScreenBounds to image coordinates
            int x = Math.floorDiv(wall.x(), scale);
            int y = Math.floorDiv(wall.y(), scale);
            int w = Math.ceilDiv(wall.width(), scale);
            int h = Math.ceilDiv(wall.height(), scale);

            // Only add if visible in the lightmap bounds
            if (x + w > 0 && x < image.getWidth() && y + h > 0 && y < image.getHeight()) {
                Area rhs = new Area(new Rectangle(x, y, w, h));
                exlusiveArea.subtract(rhs);
            }
        }
        return exlusiveArea;
    }

    private void renderDirectionalLight(final DirectionalLight directionalLight) {
        applyOpacityConfig(directionalLight.color());
        final Offset start = directionalLight.start();
        final Offset end = directionalLight.end();
        graphics.setPaint(new GradientPaint(
            (float) start.x() / scale, (float) start.y() / scale,
            AwtMapper.toAwtColor(directionalLight.color().opacity(1)),
            (float) end.x() / scale, (float) end.y() / scale,
            FADE_TO_COLOR));

        graphics.fillPolygon(directionalLight.area);
    }

    private void renderPointLight(final PointLight pointLight, final Shape clip) {
        final var lightArea = new Rectangle2D.Double(
            pointLight.position.x() / (double) scale - pointLight.radius,
            pointLight.position.y() / (double) scale - pointLight.radius,
            pointLight.radius * 2.0,
            pointLight.radius * 2.0);

        applyBackdropOccludersClip(pointLight.position, lightArea, clip);
        applyOpacityConfig(pointLight.color());
        graphics.setPaint(radialPaint(pointLight.position(), pointLight.radius(), pointLight.color()));
        graphics.fillPolygon(pointLight.area);
        graphics.setClip(null);
    }

    private void applyBackdropOccludersClip(final Offset lightPosition, final Rectangle2D.Double lightArea, final Shape clip) {
        final var clipArea = new Area(lightArea);
        removeShadowAreasFromClip(lightPosition, lightArea, clipArea);
        addOccluderAreasToClip(lightArea, clipArea);
        if (nonNull(clip)) {
            clipArea.intersect(new Area(clip));
        }
        graphics.setClip(clipArea);
    }

    private void addOccluderAreasToClip(final Rectangle2D.Double lightArea, final Area clipArea) {
        for (final var occluder : backdropOccluders) {
            if (!occluder.options.isAffectOccluder() && occluder.box.intersects(lightArea)) {
                final var occluderArea = occluder.options.isRounded()
                    ? AwtMapper.toSplinePath(toOffsets(occluder.occluderArea))
                    : occluder.occluderArea;
                clipArea.add(new Area(occluderArea));
            }
        }
    }

    private void removeShadowAreasFromClip(final Offset lightPosition, final Rectangle2D.Double lightArea, final Area clipArea) {
        for (final var occluder : backdropOccluders) {
            if (occluder.box.intersects(lightArea)) {
                final var projectedShadow = projectShadow(occluder, lightPosition);
                final var path = occluder.options.isRounded()
                    ? AwtMapper.toSplinePath(toOffsets(projectedShadow))
                    : new GeneralPath(projectedShadow);

                final Area pathArea = new Area(path);
                if (pathArea.intersects(lightArea)) {
                    clipArea.subtract(pathArea);
                }
            }
        }
    }

    private static List<Offset> toOffsets(final Polygon translatedPolygon) {
        List<Offset> translatedOffsets = new ArrayList<>();
        for (int i = 0; i < translatedPolygon.npoints; i++) {
            translatedOffsets.add(Offset.at(translatedPolygon.xpoints[i], translatedPolygon.ypoints[i]));
        }
        return translatedOffsets;
    }

    private Polygon projectShadow(final BackdropOccluder occluder, final Offset lightSource) {
        final int[] translatedX = new int[occluder.area.npoints];
        final int[] translatedY = new int[occluder.area.npoints];

        final double distortion = occluder.options.distortion().value();
        for (int i = 0; i < occluder.area.npoints; i++) {
            final double xDist = lightSource.x() / (double) scale - occluder.area.xpoints[i];
            final double yDist = lightSource.y() / (double) scale - occluder.area.ypoints[i];
            translatedX[i] = occluder.area.xpoints[i] + (int) (xDist * Math.max(1, Math.abs(xDist * distortion)) * -occluder.options.backdropDistance());
            translatedY[i] = occluder.area.ypoints[i] + (int) (yDist * Math.max(1, Math.abs(yDist * distortion)) * -occluder.options.backdropDistance());
        }

        return new Polygon(translatedX, translatedY, occluder.area.npoints);
    }

    private void renderSpotlight(final SpotLight spotLight) {
        final var paint = radialPaint(spotLight.position(), spotLight.radius(), spotLight.color());
        graphics.setPaint(paint);
        applyOpacityConfig(spotLight.color());
        graphics.fillOval(
            spotLight.position().x() / scale - spotLight.radius() / scale,
            spotLight.position().y() / scale - spotLight.radius() / scale,
            spotLight.radius() / scale * 2,
            spotLight.radius() / scale * 2);
    }

    private void renderIndirectLightSource(final IndirectLightSource indirectLightSource) {
        graphics.setComposite(LIGHTMAP_BLEND_COMPOSITE);

        graphics.setStroke(indirectLightSourceStroke);
        applyBackdropOccludersClip(indirectLightSource.box.center(), boundsToRectangle(indirectLightSource.box()), null);

        for (final var ray : indirectLightSource.rays) {
            final int startX = (int) (ray.start.x() / (double) scale);
            final int startY = (int) (ray.start.y() / (double) scale);
            final int endX = (int) (ray.end.x() / (double) scale);
            final int endY = (int) (ray.end.y() / (double) scale);

            graphics.setPaint(new GradientPaint(startX, startY, AwtMapper.toAwtColor(ray.startColor), endX, endY, AwtMapper.toAwtColor(ray.endColor)));
            graphics.drawLine(startX, startY, endX, endY);
        }
    }

    private Rectangle2D.Double boundsToRectangle(final ScreenBounds bounds) {
        return new Rectangle2D.Double(
            (double) bounds.x() / scale,
            (double) bounds.y() / scale,
            (double) bounds.width() / scale,
            (double) bounds.height() / scale);
    }

    private void renderAreaLight(final AreaLight light) {
        final int curveRadius = (int) (light.curveRadius / scale);
        final var screenBounds = light.isFadeout
            ? new ScreenBounds(
            (int) ((light.bounds.offset().x() - light.curveRadius) / scale),
            (int) ((light.bounds.offset().y() - light.curveRadius) / scale),
            (int) ((light.bounds.width() + 2.0 * light.curveRadius) / scale),
            (int) ((light.bounds.height() + 2.0 * light.curveRadius) / scale))
            : new ScreenBounds(
            light.bounds.offset().x() / scale,
            light.bounds.offset().y() / scale,
            light.bounds.width() / scale,
            light.bounds.height() / scale);

        final var drawOptions = light.isFadeout
            ? RectangleDrawOptions.fading(light.color).curveRadius(curveRadius)
            : RectangleDrawOptions.filled(light.color).curveRadius(curveRadius);

        final var screenArea = new Rectangle2D.Double(
            screenBounds.x(), screenBounds.y(), screenBounds.width(), screenBounds.height()
        );
        applyBackdropOccludersClip(light.bounds.center(), screenArea, null);
        applyOpacityConfig(Color.BLACK);
        DefaultRenderer.drawRectangleInContext(graphics, screenBounds.offset(), screenBounds.size(), drawOptions);
        graphics.setClip(null);
    }

    private void renderOrthographicWall(final ScreenBounds orthographicWall) {
        final int startX = Math.floorDiv(orthographicWall.x(), scale);
        final int startY = Math.floorDiv(orthographicWall.y(), scale);
        final int endX = Math.ceilDiv(orthographicWall.x() + orthographicWall.width(), scale);
        final int endY = Math.ceilDiv(orthographicWall.y() + orthographicWall.height(), scale);

        final int maxY = orthographicWall.offset().y() / scale + orthographicWall.height() / scale;
        for (final var light : pointLights) {
            if (orthographicWall.contains(light.position) || (light.position.y() / scale >= maxY && createLightBox(light.position, light.radius).intersects(orthographicWall))) {
                final var clip = new Rectangle2D.Double(startX, startY, endX - startX, endY - startY);
                renderPointLight(light, clip);
            }
        }
    }

    private static ScreenBounds createLightBox(final Offset position, final int radius) {
        return new ScreenBounds(position.x() - radius, position.y() - radius, radius * 2, radius * 2);
    }

    private void applyOpacityConfig(final Color color) {
        graphics.setComposite(new LightmapBlendComposite(color.opacity()));
    }

    private RadialGradientPaint radialPaint(final Offset position, final int radius, final Color color) {
        final var usedRadius = Math.max(radius, scale);
        final var colors = new java.awt.Color[]{AwtMapper.toAwtColor(color.opacity(1)), FADE_TO_COLOR};

        return new RadialGradientPaint(
            position.x() / (float) scale,
            position.y() / (float) scale,
            usedRadius / (float) scale,
            fractions, colors);
    }

}