package dev.screwbox.core.graphics;

import dev.screwbox.core.Percent;
import dev.screwbox.core.RenderingApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.verification.VerificationMode;

import static dev.screwbox.core.graphics.GraphicsConfigurationEvent.ConfigurationProperty.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@MockitoSettings
class GraphicsConfigurationTest {

    GraphicsConfiguration graphicsConfiguration;

    @Mock
    GraphicsConfigurationListener graphicsConfigListener;

    @BeforeEach
    void beforeEach() {
        graphicsConfiguration = new GraphicsConfiguration(RenderingApi.DIRECT_3D);
        graphicsConfiguration.addListener(graphicsConfigListener);
    }

    @Test
    void setLightmapBlur_blurIsTooHigh_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setLightmapBlur(24))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("lightmap blur must be in range 0 (no blur) to 20 (heavy blur) (actual value: 24)");
    }

    @Test
    void setLightFalloff_half_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLightFalloff(Percent.half());

        assertThat(graphicsConfiguration.lightFalloff()).isEqualTo(Percent.half());
        verifyEventPosted(LIGHT_FALLOFF, times(1));
    }

    @Test
    void setLightFalloff_null_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setLightFalloff(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("light falloff must not be null");
    }

    @Test
    void addListener_listenerNull_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.addListener(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("listener must not be null");
    }

    @Test
    void setLightmapBlur_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLightmapBlur(2);

        assertThat(graphicsConfiguration.lightmapBlur()).isEqualTo(2);
        verifyEventPosted(LIGHT_BLUR, times(1));
    }

    @Test
    void setUseAntialiasing_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setUseAntialiasing(true);

        assertThat(graphicsConfiguration.isUseAntialiasing()).isTrue();
        verifyEventPosted(ANTIALIASING, times(1));
    }

    @Test
    void setResolution_resolutionSet_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setResolution(640, 480);

        assertThat(graphicsConfiguration.resolution()).isEqualTo(Size.of(640, 480));
        verifyEventPosted(RESOLUTION, times(1));
    }

    @Test
    void setResolution_resolutionNull_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setResolution(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("resolution must not be null");
    }

    @Test
    void toggleFullscreen_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.toggleFullscreen();

        assertThat(graphicsConfiguration.isFullscreen()).isTrue();

        graphicsConfiguration.toggleFullscreen();

        assertThat(graphicsConfiguration.isFullscreen()).isFalse();
        verifyEventPosted(FULLSCREEN, times(2));
    }

    @Test
    void toggleAntialiasing_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.toggleAntialiasing();

        assertThat(graphicsConfiguration.isUseAntialiasing()).isTrue();

        graphicsConfiguration.toggleAntialiasing();

        assertThat(graphicsConfiguration.isUseAntialiasing()).isFalse();
        verifyEventPosted(ANTIALIASING, times(2));
    }

    @Test
    void setBackgroundColor_colorNull_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setBackgroundColor(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("background color must not be null");
    }

    @Test
    void setBackgroundColor_colorBlue_setsBackgroundColorBlueAndNotifiesListeners() {
        graphicsConfiguration.setBackgroundColor(Color.BLUE);

        assertThat(graphicsConfiguration.backgroundColor()).isEqualTo(Color.BLUE);
        verifyEventPosted(BACKGROUND_COLOR, times(1));
    }

    @Test
    void setLightEnabled_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLightEnabled(true);

        assertThat(graphicsConfiguration.isLightEnabled()).isTrue();
        verifyEventPosted(LIGHT_ENABLED, times(1));
    }

    @Test
    void setAutoEnableLight_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setAutoEnableLight(false);

        assertThat(graphicsConfiguration.isAutoEnableLight()).isFalse();
        verifyEventPosted(AUTO_ENABLE_LIGHT, times(1));
    }

    @Test
    void setOverlayShader_setsOverlayShaderAndNotifiesListeners() {
        graphicsConfiguration.setOverlayShader(ShaderBundle.WATER);

        assertThat(graphicsConfiguration.overlayShader()).isEqualTo(ShaderBundle.WATER.get());
        verifyEventPosted(OVERLAY_SHADER, times(1));
    }

    @Test
    void setLensFlaresEnabled_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLensFlareEnabled(false);

        assertThat(graphicsConfiguration.isLensFlareEnabled()).isFalse();
        verifyEventPosted(LENS_FLARE_ENABLED, times(1));
    }

    @Test
    void toggleLensFlare_invertsLensFlareSettingAndNotifiesListeners() {
        assertThat(graphicsConfiguration.isLensFlareEnabled()).isTrue();
        graphicsConfiguration.toggleLensFlare();
        assertThat(graphicsConfiguration.isLensFlareEnabled()).isFalse();
        graphicsConfiguration.toggleLensFlare();
        assertThat(graphicsConfiguration.isLensFlareEnabled()).isTrue();

        verifyEventPosted(LENS_FLARE_ENABLED, times(2));
    }

    @Test
    void setLightQuality_percentMax_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLightQuality(Percent.max());

        assertThat(graphicsConfiguration.lightQuality()).isEqualTo(Percent.max());
        verifyEventPosted(LIGHT_QUALITY, times(1));
    }

    @Test
    void setLightQuality_null_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setLightQuality(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("light quality must not be null");
    }

    @Test
    void setShockwaveCellLimit_oneThousend_setsNewLimit() {
        graphicsConfiguration.setShockwaveCellLimit(1000);

        assertThat(graphicsConfiguration.shockwaveCellLimit()).isEqualTo(1000);
        verifyEventPosted(SHOCKWAVE_CELL_LIMIT, times(1));
    }

    @Test
    void setShockwaveCellLimit_negativeValues_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setShockwaveCellLimit(-40))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("shockwave cell limit must be in range 500 to 50,000 (actual value: -40)");
    }

    @Test
    void resolutionScale_defaultResolution_isOne() {
        assertThat(graphicsConfiguration.resolutionScale()).isOne();
    }

    @Test
    void resolutionScale_4kResolution_isThree() {
        graphicsConfiguration.setResolution(3840, 2160);

        assertThat(graphicsConfiguration.resolutionScale()).isEqualTo(3.0);
    }

    @Test
    void setIndirectLightIntensity_null_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setIndirectLightIntensity(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("intensity must not be null");
    }

    @Test
    void setIndirectLightIntensity_percentMax_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setIndirectLightIntensity(Percent.max());

        assertThat(graphicsConfiguration.indirectLightIntensity()).isEqualTo(Percent.max());
        verifyEventPosted(INDIRECT_LIGHT_INTENSITY, times(1));
    }

    @Test
    void setLightBounceIntensityLoss_null_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setLightBounceIntensityLoss(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("loss must not be null");
    }

    @Test
    void setLightBounceIntensityLoss_max_throwsException() {
        var max = Percent.max();
        assertThatThrownBy(() -> graphicsConfiguration.setLightBounceIntensityLoss(max))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("loss must below maximum value");
    }

    @Test
    void setLightBounceIntensityLoss_twentyPercent_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLightBounceIntensityLoss(Percent.of(0.2));

        assertThat(graphicsConfiguration.lightBounceIntensityLoss()).isEqualTo(Percent.of(0.2));
        verifyEventPosted(LIGHT_BOUNCE_INTENSITY_LOSS, times(1));
    }

    @Test
    void setLightBounceLengthLoss_null_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setLightBounceLengthLoss(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("loss must not be null");
    }

    @Test
    void setLightBounceLengthLoss_max_throwsException() {
        var max = Percent.max();
        assertThatThrownBy(() -> graphicsConfiguration.setLightBounceLengthLoss(max))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("loss must below maximum value");
    }

    @Test
    void setLightBounceLengthLoss_thirtyPercent_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setLightBounceLengthLoss(Percent.of(0.3));

        assertThat(graphicsConfiguration.lightBounceLengthLoss()).isEqualTo(Percent.of(0.3));
        verifyEventPosted(LIGHT_BOUNCE_LENGTH_LOSS, times(1));
    }

    @Test
    void setMaxLightBounces_negativeValue_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setMaxLightBounces(-1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("max light bounces must be positive (actual value: -1)");
    }

    @Test
    void setMaxLightBounces_four_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setMaxLightBounces(4);

        assertThat(graphicsConfiguration.maxLightBounces()).isEqualTo(4);
        verifyEventPosted(MAX_LIGHT_BOUNCES, times(1));
    }

    @Test
    void setIndirectLightDiameter_outOfRange_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setIndirectLightDiameter(3))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("diameter must be in range 4 to 64 (actual value: 3.0)");
    }

    @Test
    void setIndirectLightDiameter_twenty_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setIndirectLightDiameter(20);
        assertThat(graphicsConfiguration.indirectLightDiameter()).isEqualTo(20f);

        verifyEventPosted(INDIRECT_LIGHT_DIAMETER, times(1));
    }

    @Test
    void isIndirectLightEnabled_zeroBounces_isFalse() {
        graphicsConfiguration.setMaxLightBounces(0);

        assertThat(graphicsConfiguration.isIndirectLightEnabled()).isFalse();
    }

    @Test
    void isIndirectLightEnabled_zeroIntensity_isFalse() {
        graphicsConfiguration.setIndirectLightIntensity(Percent.zero());

        assertThat(graphicsConfiguration.isIndirectLightEnabled()).isFalse();
    }

    @Test
    void isIndirectLightEnabled_twoBouncesAndSomeIntensity_isTrue() {
        assertThat(graphicsConfiguration.isIndirectLightEnabled()).isTrue();
    }

    @Test
    void setSmokeScale_scaleZero_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setSmokeScale(0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("smoke scale must be between 1 and 8 (actual value: 0)");
    }

    @Test
    void setSmokeScale_scaleSix_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setSmokeScale(6);

        assertThat(graphicsConfiguration.smokeScale()).isEqualTo(6);
        verifyEventPosted(SMOKE_SCALE, times(1));
    }

    @Test
    void setSmokeEnabled_true_enablesSmokeAndNotifiesListeners() {
        graphicsConfiguration.setSmokeEnabled(true);

        assertThat(graphicsConfiguration.isSmokeEnabled()).isTrue();
        verifyEventPosted(SMOKE_ENABLED, times(1));
    }

    @Test
    void setSmokeBlur_outOfRange_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setSmokeBlur(40))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("smoke blur must be between 0 and 20 (actual value: 40)");
    }

    @Test
    void setSmokeBlur_eight_setsBlurToEight() {
        graphicsConfiguration.setSmokeBlur(8);

        assertThat(graphicsConfiguration.smokeBlur()).isEqualTo(8);
        verifyEventPosted(SMOKE_BLUR, times(1));
    }

    @Test
    void setSmokeCellSize_outOfRange_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setSmokeCellSize(-1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("smoke cell size must be between 2 and 32 (actual value: -1)");
    }

    @Test
    void setSmokeCellSize_twenty_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setSmokeCellSize(20);
        assertThat(graphicsConfiguration.smokeCellSize()).isEqualTo(20);
        verifyEventPosted(SMOKE_CELL_SIZE, times(1));
    }

    @Test
    void setSmokeCellPadding_outOfRange_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setSmokeCellPadding(-1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("smoke cell padding must be between 0 and 128 (actual value: -1)");
    }

    @Test
    void setSmokeCellPadding_twenty_updatesOptionAndNotifiesListeners() {
        graphicsConfiguration.setSmokeCellPadding(20);
        assertThat(graphicsConfiguration.smokeCellPadding()).isEqualTo(20);
        verifyEventPosted(SMOKE_CELL_PADDING, times(1));
    }

    @Test
    void setSmokeAutoEnable_false_disablesAutoEnableAndNotifiesListeners() {
        graphicsConfiguration.setAutoEnableSmoke(false);
        assertThat(graphicsConfiguration.isAutoEnableSmoke()).isFalse();
        verifyEventPosted(SMOKE_AUTO_ENABLE, times(1));
    }

    @Test
    void setIndirectLightRaySpacing_threeDegrees_setsIndirectLightRaySpacingAndNotifiesListeners() {
        graphicsConfiguration.setIndirectLightRaySpacing(3.0);
        assertThat(graphicsConfiguration.indirectLightRaySpacing()).isEqualTo(3.0);
        verifyEventPosted(INDIRECT_LIGHT_RAY_SPACING, times(1));
    }

    @Test
    void setIndirectLightRaySpacing_zeroDegrees_throwsException() {
        assertThatThrownBy(() -> graphicsConfiguration.setIndirectLightRaySpacing(0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("indirect light ray spacing must be in range 0.1 to 4.0 (actual value: 0.0)");
    }

    @Test
    void enableDitheredLightStepping_validStepCount_enablesLightSteppingAndNotifiesListeners() {
        graphicsConfiguration.enableDitheredLightStepping(4);

        assertThat(graphicsConfiguration.lightStepCount()).isEqualTo(4);
        assertThat(graphicsConfiguration.isLightDitheringEnabled()).isTrue();
        verifyEventPosted(LIGHT_STEPPING, times(1));
    }

    @Test
    void enableSmoothLightStepping_validStepCount_enablesLightSteppingAndNotifiesListeners() {
        graphicsConfiguration.enableSmoothLightStepping(7);

        assertThat(graphicsConfiguration.lightStepCount()).isEqualTo(7);
        assertThat(graphicsConfiguration.isLightDitheringEnabled()).isFalse();
        verifyEventPosted(LIGHT_STEPPING, times(1));
    }

    @Test
    void disableLightStepping_ditheredLightSteppingIsEnabled_disablesLightSteppingAndNotifiesListeners() {
        graphicsConfiguration.enableDitheredLightStepping(7);

        graphicsConfiguration.disableLightStepping();

        assertThat(graphicsConfiguration.lightStepCount()).isNull();
        assertThat(graphicsConfiguration.isLightDitheringEnabled()).isFalse();

        verifyEventPosted(LIGHT_STEPPING, times(2));
    }

    private void verifyEventPosted(final GraphicsConfigurationEvent.ConfigurationProperty configurationProperty, final VerificationMode times) {
        verify(graphicsConfigListener, times)
            .configurationChanged(argThat(event -> event.changedProperty().equals(configurationProperty)));
    }
}
