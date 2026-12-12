package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Frame;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.options.RectangleDrawOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.*;
import java.awt.image.BufferedImage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.offset;

class ImageOperationsTest {

    private static final Image SOME_IMAGE = Frame.fromFile("tile.bmp").image();

    @Test
    void invertOpacity_supportedType_invertsOpacity() {
        var image = Frame.fromFile("transparent.png").image();
        assertThat(Frame.fromImage(image).colorAt(0, 0)).isEqualTo(Color.TRANSPARENT);

        var supportedImage = ImageOperations.cloneImage(image);

        ImageOperations.invertOpacity(supportedImage, false);

        assertThat(Frame.fromImage(supportedImage).colorAt(0, 0)).isEqualTo(Color.BLACK);
    }

    @Test
    void invertOpacity_preventTransparentColoredPixels_preventsTransparentPixelsWhenColored() {
        var image = Sprite.pixel(Color.BLUE).singleImage();
        var supportedImage = ImageOperations.cloneImage(image);

        ImageOperations.invertOpacity(supportedImage, true);

        assertThat(Frame.fromImage(supportedImage).colorAt(0, 0).opacity().value()).isEqualTo(0.004, offset(0.001));
    }

    @Test
    void toBufferedImage_alreadyABufferedImage_createsClone() {
        BufferedImage result = ImageOperations.cloneImage(SOME_IMAGE);

        assertThat(result).isNotEqualTo(SOME_IMAGE);
    }

    @ParameterizedTest
    @CsvSource({"10,40", "40,195", "190,190"})
    void stackImages_distinctSizes_throwsException(int width, int height) {
        BufferedImage top = ImageOperations.createImage(Size.of(40, 190));
        BufferedImage bottom = ImageOperations.createImage(Size.of(width, height));

        assertThatThrownBy(() -> ImageOperations.stackImages(top, bottom))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("images must have same size");
    }

    @Test
    void stackImages_distinctSizes_throwsException() {
        BufferedImage onePixelImage = Sprite.pixel(Color.BLUE).singleImage();

        assertThatThrownBy(() -> ImageOperations.stackImages(SOME_IMAGE, onePixelImage))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("images must have same size");
    }

    @Test
    void stackImages_sameImageSize_stacksImages() {
        BufferedImage blue = Sprite.pixel(Color.BLUE).singleImage();
        BufferedImage red = Sprite.pixel(Color.RED.opacity(0.5)).singleImage();

        var stacked = ImageOperations.stackImages(blue, red);

        assertThat(Frame.fromImage(stacked).colorAt(0, 0)).isEqualTo(Color.rgb(127, 0, 128));
    }


    @Test
    void quantizeAlpha_noDithering_updatesImage() {
        var image = ImageOperations.createImage(40, 40);
        var frame = Frame.fromImage(image);
        frame.canvas().drawRectangle(Offset.at(10, 10), Size.of(30, 30), RectangleDrawOptions.fading(Color.RED).curveRadius(10));

        ImageOperations.quantizeAlpha(frame.image(), 4, false);

        assertThat(frame.colorAt(0, 0)).isEqualTo(Color.TRANSPARENT);
        assertThat(frame.colorAt(14, 16)).isEqualTo(Color.rgb(1432158208));
        assertThat(frame.colorAt(30, 30)).isEqualTo(Color.RED);
        assertThat(frame.colorAt(22, 17)).isEqualTo(Color.rgb(-1430257664));

        assertThat(frame.colors().stream().map(Color::alpha).distinct().count()).isEqualTo(5L);
    }

    @Test
    void quantizeAlpha_withDithering_updatesImage() {
        var image = ImageOperations.createImage(40, 40);
        var frame = Frame.fromImage(image);
        frame.canvas().drawRectangle(Offset.at(10, 10), Size.of(30, 30), RectangleDrawOptions.fading(Color.RED).curveRadius(10));

        ImageOperations.quantizeAlpha(frame.image(), 4, true);

        assertThat(frame.colorAt(0, 0)).isEqualTo(Color.TRANSPARENT);
        assertThat(frame.colorAt(14, 16)).isEqualTo(Color.rgb(0));
        assertThat(frame.colorAt(30, 30)).isEqualTo(Color.RED);
        assertThat(frame.colorAt(22, 17)).isEqualTo(Color.rgb(-1430257664));

        assertThat(frame.colors().stream().map(Color::alpha).distinct().count()).isEqualTo(5L);
    }
}