package dev.screwbox.core.graphics.shader;

import dev.screwbox.core.Percent;
import dev.screwbox.core.graphics.Frame;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static dev.screwbox.core.test.TestSupport.verifyIsSameImage;

class RotationShaderTest {

    private static final BufferedImage SOURCE = Frame.fromFile("tile.bmp").image();

    @Test
    void apply_halfProgress_returnsRotated() {
        var result = new RotationShader().apply(SOURCE, Percent.zero());

        verifyIsSameImage(result, "shader/apply_halfProgress_returnsRotated.png");
    }


}
