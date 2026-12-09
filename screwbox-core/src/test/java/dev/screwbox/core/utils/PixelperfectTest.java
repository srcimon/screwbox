package dev.screwbox.core.utils;

import dev.screwbox.core.Bounds;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static dev.screwbox.core.Bounds.$$;
import static org.assertj.core.api.Assertions.assertThat;

class PixelperfectTest {

    @Test
    void bounds_notPixelperfect_returnsPixelperfectBounds() {
        Bounds bounds = $$(12.123, 1239.40, 129.60, 132.40);

        var result = Pixelperfect.bounds(bounds);

        assertThat(result).isEqualTo($$(12, 1238, 130.0, 134.0));
    }

    @ParameterizedTest
    @CsvSource({
        "10.2,1,0",
        "17.2,3,16.0",
        "14.2,8,14.0"
    })
    void zoomedValue_differentInputs_calculatesPixelperfectValue(double value, double zoom, double expectedValue) {
        var result = Pixelperfect.zoomedValue(value, zoom);
        assertThat(result).isEqualTo(expectedValue);
    }
}
