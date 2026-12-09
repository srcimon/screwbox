package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.Duration;
import dev.screwbox.core.Vector;
import dev.screwbox.core.graphics.*;
import dev.screwbox.core.graphics.Canvas;
import dev.screwbox.core.graphics.Graphics;
import dev.screwbox.core.graphics.GraphicsConfiguration;
import dev.screwbox.core.graphics.internal.renderer.RenderPipeline;
import dev.screwbox.core.graphics.light.Light;
import dev.screwbox.core.graphics.postprocessing.PostProcessing;
import dev.screwbox.core.graphics.smoke.Smoke;

import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class DefaultGraphics implements Graphics {

    private final GraphicsConfiguration configuration;
    private final DefaultWorld world;
    private final Light light;
    private final DefaultScreen screen;
    private final RenderPipeline renderPipeline;
    private final ViewportManager viewportManager;
    private final AttentionFocus attentionFocus;
    private final PostProcessing postProcessing;
    private final Smoke smoke;

    public DefaultGraphics(final GraphicsConfiguration configuration,
                           final DefaultScreen screen,
                           final RenderPipeline renderPipeline,
                           final ViewportManager viewportManager,
                           final PostProcessing postProcessing,
                           final Light light,
                           final Smoke smoke) {
        this.configuration = configuration;
        this.screen = screen;
        this.renderPipeline = renderPipeline;
        this.viewportManager = viewportManager;
        this.postProcessing = postProcessing;
        this.attentionFocus = new AttentionFocus(viewportManager);
        this.world = new DefaultWorld(viewportManager);
        this.light = light;
        this.smoke = smoke;
    }

    @Override
    public Bounds visibleArea() {
        return viewportManager.defaultViewport().visibleArea();
    }

    @Override
    public Smoke smoke() {
        return smoke;
    }

    @Override
    public Viewport viewportAt(final Offset offset) {
        return viewportManager.calculateHoverViewport(offset);
    }

    @Override
    public Graphics enableSplitScreenMode(final SplitScreenOptions options) {
        viewportManager.enableSplitscreenMode(options);
        return this;
    }

    @Override
    public Graphics disableSplitScreenMode() {
        viewportManager.disableSplitscreenMode();
        return this;
    }

    @Override
    public Optional<Viewport> viewport(final int index) {
        return viewportManager.viewport(index);
    }

    @Override
    public boolean isSplitScreenModeEnabled() {
        return viewportManager.isSplitscreenModeEnabled();
    }

    @Override
    public List<Viewport> viewports() {
        return viewportManager.viewports();
    }

    @Override
    public Viewport primaryViewport() {
        return viewportManager.primaryViewport();
    }

    @Override
    public GraphicsConfiguration configuration() {
        return configuration;
    }

    @Override
    public World world() {
        return world;
    }

    @Override
    public Camera camera() {
        return viewportManager.defaultViewport().camera();
    }

    @Override
    public Canvas canvas() {
        return viewportManager.defaultViewport().canvas();
    }

    @Override
    public Vector toWorld(final Offset offset) {
        return viewportManager.defaultViewport().toWorld(offset);
    }

    @Override
    public int toCanvas(double distance) {
        return viewportManager.defaultViewport().toCanvas(distance);
    }

    @Override
    public ScreenBounds toCanvas(final Bounds bounds) {
        return viewportManager.defaultViewport().toCanvas(bounds);
    }

    @Override
    public ScreenBounds toCanvas(final Bounds bounds, final double parallaxX, final double parallaxY) {
        return viewportManager.defaultViewport().toCanvas(bounds, parallaxX, parallaxY);
    }

    @Override
    public Offset toCanvas(final Vector position) {
        return viewportManager.defaultViewport().toCanvas(position);
    }

    @Override
    public Offset pixelperfectOffset() {
        return viewportManager.defaultViewport().pixelperfectOffset();
    }

    @Override
    public Offset toCanvasPixelperfect(final Vector position) {
        return viewportManager.defaultViewport().toCanvasPixelperfect(position);
    }

    @Override
    public ScreenBounds toCanvasPixelperfect(final Bounds bounds) {
        return viewportManager.defaultViewport().toCanvasPixelperfect(bounds);
    }

    @Override
    public List<String> availableFonts() {
        return Stream.of(GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts())
            .map(Font::getFontName)
            .toList();
    }

    @Override
    public Duration renderDuration() {
        return renderPipeline.renderDuration();
    }

    @Override
    public int renderTaskCount() {
        return renderPipeline.renderTaskCount();
    }

    @Override
    public boolean isWithinDistanceToVisibleArea(final Vector position, final double distance) {
        return attentionFocus.isWithinDistanceToVisibleArea(position, distance);
    }

    @Override
    public boolean isVisible(final Bounds bounds) {
        return attentionFocus.isVisible(bounds);
    }

    @Override
    public Light light() {
        return light;
    }

    @Override
    public PostProcessing postProcessing() {
        return postProcessing;
    }

    @Override
    public Screen screen() {
        return screen;
    }

    @Override
    public Canvas createCanvas(final Offset offset, final Size size) {
        return screen.createCanvas(offset, size);
    }

}
