package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.Duration;
import dev.screwbox.core.RenderingApi;
import dev.screwbox.core.graphics.GraphicsConfiguration;
import dev.screwbox.core.graphics.ScreenBounds;
import dev.screwbox.core.graphics.SplitScreenOptions;
import dev.screwbox.core.graphics.internal.renderer.DefaultRenderer;
import dev.screwbox.core.graphics.internal.renderer.RenderPipeline;
import dev.screwbox.core.graphics.light.Light;
import dev.screwbox.core.graphics.postprocessing.PostProcessing;
import dev.screwbox.core.graphics.smoke.Smoke;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@MockitoSettings
class DefaultGraphicsTest {

    @InjectMocks
    DefaultGraphics graphics;

    @Mock
    RenderPipeline renderPipeline;

    @Mock
    DefaultScreen screen;

    @Mock
    PostProcessing postProcessing;

    @Mock
    Light light;

    @Mock
    Smoke smoke;

    @BeforeEach
    void setUp() {
        GraphicsConfiguration configuration = new GraphicsConfiguration(RenderingApi.DIRECT_3D);
        DefaultCanvas canvas = new DefaultCanvas(new DefaultRenderer(), new ScreenBounds(0, 0, 640, 480));
        DefaultViewport viewport = new DefaultViewport(canvas, new DefaultCamera(canvas));
        graphics = new DefaultGraphics(configuration, screen, renderPipeline, new ViewportManager(viewport, renderPipeline), postProcessing, light, smoke);
    }

    @Test
    void renderDuration_returnsRenderDurationFromPipeline() {
        when(renderPipeline.renderDuration()).thenReturn(Duration.ofMicros(20));
        assertThat(graphics.renderDuration()).isEqualTo(Duration.ofMicros(20));
    }

    @Test
    void renderTaskCount_returnsRenderTaskCountFromPipeline() {
        when(renderPipeline.renderTaskCount()).thenReturn(413);
        assertThat(graphics.renderTaskCount()).isEqualTo(413);
    }

    @Test
    void enableSplitScreenMode_twoViewports_setsSplitScreenModeEnabled() {
        graphics.enableSplitScreenMode(SplitScreenOptions.viewports(2));
        assertThat(graphics.isSplitScreenModeEnabled()).isTrue();
    }

    @Test
    void disableSplitScreenMode_splitScreenModeEnabled_disablesSplitScreenMode() {
        graphics.enableSplitScreenMode(SplitScreenOptions.viewports(2));

        graphics.disableSplitScreenMode();

        assertThat(graphics.isSplitScreenModeEnabled()).isFalse();
    }

    @Test
    void viewport_secondViewportWithoutSplitscreen_isEmpty() {
        assertThat(graphics.viewport(1)).isEmpty();
    }

    @Test
    void viewport_secondViewportWithSplitscreen_isNotEmpty() {
        graphics.enableSplitScreenMode(SplitScreenOptions.viewports(2));

        assertThat(graphics.viewport(0)).isNotEmpty();
        assertThat(graphics.viewport(1)).isNotEmpty();
    }

}
