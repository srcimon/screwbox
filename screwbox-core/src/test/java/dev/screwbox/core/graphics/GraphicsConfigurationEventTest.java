package dev.screwbox.core.graphics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static dev.screwbox.core.graphics.GraphicsConfigurationEvent.ConfigurationProperty.LIGHT_BLUR;
import static dev.screwbox.core.graphics.GraphicsConfigurationEvent.ConfigurationProperty.LIGHT_ENABLED;
import static dev.screwbox.core.graphics.GraphicsConfigurationEvent.ConfigurationProperty.RESOLUTION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GraphicsConfigurationEventTest {

    GraphicsConfigurationEvent event;

    @BeforeEach
    void setUp() {
        event = new GraphicsConfigurationEvent(this, LIGHT_BLUR);
    }

    @Test
    void matchesOneOf_doesNotMatchAny_isFalse() {
        assertThat(event.matchesOneOf(LIGHT_ENABLED, RESOLUTION)).isFalse();
    }

    @Test
    void matchesOneOf_matchesSecond_isTrue() {
        assertThat(event.matchesOneOf(LIGHT_ENABLED, LIGHT_BLUR, RESOLUTION)).isTrue();
    }

    @Test
    void matchesOneOf_noPropertiesSpecified_throwsException() {
        assertThatThrownBy(() -> event.matchesOneOf())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("at least one property must be specified");
    }
}
