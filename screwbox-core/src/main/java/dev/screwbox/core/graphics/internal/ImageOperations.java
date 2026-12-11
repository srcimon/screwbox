package dev.screwbox.core.graphics.internal;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Time;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.utils.Validate;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageFilter;
import java.awt.image.ImageProducer;
import java.awt.image.VolatileImage;
import java.util.Objects;

import static java.awt.RenderingHints.*;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB_PRE;
import static java.lang.Math.clamp;
import static java.util.Objects.isNull;

public final class ImageOperations {

    private static final Toolkit TOOLKIT = Toolkit.getDefaultToolkit();
    private static final GraphicsConfiguration GRAPHICS_CONFIGURATION = GraphicsEnvironment.isHeadless()
        ? null
        : GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();

    private ImageOperations() {
    }

    public static void applyHighPerformanceRenderingHints(final Graphics2D graphics) {
        graphics.setRenderingHint(KEY_DITHERING, VALUE_DITHER_DISABLE);
        graphics.setRenderingHint(KEY_RENDERING, VALUE_RENDER_SPEED);
        graphics.setRenderingHint(KEY_COLOR_RENDERING, VALUE_COLOR_RENDER_SPEED);
        graphics.setRenderingHint(KEY_ALPHA_INTERPOLATION, VALUE_ALPHA_INTERPOLATION_SPEED);
    }

    public static BufferedImage applyFilter(final Image image, final ImageFilter filter) {
        final ImageProducer imageProducer = new FilteredImageSource(image.getSource(), filter);
        final Image filteredImage = TOOLKIT.createImage(imageProducer);
        return cloneImage(filteredImage);
    }

    public static Image addBorder(final Image image, final int width, final Color color) {
        Validate.positive(width, "width must be positive");
        Objects.requireNonNull(color, "color must not be null");
        final int resultWidth = image.getWidth(null) + width * 2;
        final int resultHeight = image.getHeight(null) + width * 2;
        final var newImage = createImage(resultWidth, resultHeight);
        final var graphics = newImage.getGraphics();
        if (color.isVisible()) {
            graphics.setColor(AwtMapper.toAwtColor(color));
            graphics.fillRect(0, 0, resultWidth, resultHeight);
        }
        graphics.drawImage(image, width, width, null);
        graphics.dispose();
        return newImage;
    }

    public static BufferedImage createImage(final int width, final int height) {
        return isNull(GRAPHICS_CONFIGURATION)
            ? new BufferedImage(width, height, TYPE_INT_ARGB)
            : GRAPHICS_CONFIGURATION.createCompatibleImage(width, height, Transparency.TRANSLUCENT);
    }

    public static BufferedImage createImage(final Size size) {
        return createImage(size.width(), size.height());
    }

    public static BufferedImage createEmptyImageOfSameSize(final Image source) {
        return createImage(source.getWidth(null), source.getHeight(null));
    }

    public static BufferedImage toBufferedImage(final Image image) {
        return image instanceof BufferedImage bufferedImage
            ? bufferedImage
            : cloneImage(image);
    }

    public static BufferedImage cloneImage(final Image source, Size size) {
        final var clone = createImage(size);
        final var graphics = clone.getGraphics();
        graphics.drawImage(source, 0, 0, null);
        graphics.dispose();
        return clone;
    }

    public static BufferedImage cloneImage(final Image source) {
        final var clone = createEmptyImageOfSameSize(source);
        final var graphics = clone.getGraphics();
        graphics.drawImage(source, 0, 0, null);
        graphics.dispose();
        return clone;
    }

    public static BufferedImage stackImages(final Image bottom, final Image top) {
        Validate.isTrue(bottom.getHeight(null) == top.getHeight(null) && bottom.getWidth(null) == top.getWidth(null), "images must have same size");
        final var result = ImageOperations.cloneImage(bottom);
        var graphics = result.createGraphics();
        graphics.drawImage(top, 0, 0, null);
        graphics.dispose();
        return result;
    }

    /**
     * Inverts opacity of {@link BufferedImage}. Supports only {@link BufferedImage#TYPE_INT_ARGB} and {@link BufferedImage#TYPE_INT_ARGB_PRE} at the moment.
     *
     * @param preserveColor specify if colored pixels should be prevented from getting totally transparent
     */
    public static void invertOpacity(final BufferedImage image, final boolean preserveColor) {
        Validate.isTrue(image.getType() == TYPE_INT_ARGB_PRE || image.getType() == TYPE_INT_ARGB, "image type not supported: " + image.getType());
        final int[] pixels = getPixelValues(image);
        final int numPixels = pixels.length;
        for (int i = 0; i < numPixels; i++) {
            final int currentPixel = pixels[i];
            final int rgbChannels = currentPixel & 0x00FFFFFF;
            final int invertedAlpha = Math.max(preserveColor ? 1 : 0, 255 - Color.alphaValue(currentPixel));
            pixels[i] = (invertedAlpha << 24) | rgbChannels;
        }
    }

    /**
     * Blurs the specified image.
     *
     * @since 3.22.0
     */
    public static void blurImage(final BufferedImage image, final int radius) {
        Validate.range(radius, 1, 20, "radius must be in range 1 to 20");
        final int[] pixels = getPixelValues(image);
        final int[] temp = new int[pixels.length];
        blurPassHorizontal(pixels, temp, image.getWidth(), image.getHeight(), radius);
        blurPassVertical(temp, pixels, image.getHeight(), image.getWidth(), radius);
//        Time t = Time.now();
        quantizeRetroStyle(pixels, 4, 6);
//        System.out.println(Duration.since(t).nanos());
    }

    public static VolatileImage createVolatileImage(final Size size) {
        return GRAPHICS_CONFIGURATION.createCompatibleVolatileImage(size.width(), size.height());
    }

    public static int[] quantizeRetroStyle(int[] pixels, int rgbBits, int alphaLevels) {
        if (pixels == null) return null;

        int len = pixels.length;
        if (len == 0) return new int[0];

        int[] out = new int[len];

        // --- 1. Precompute Constants & LUTs (Outside the hot loop) ---

        // Clamp bits/levels
        int rgbBitsClamped = rgbBits < 1 ? 1 : (rgbBits > 8 ? 8 : rgbBits);
        int rgbLevels = 1 << rgbBitsClamped;
        int aLevels = alphaLevels < 1 ? 1 : (alphaLevels > 256 ? 256 : alphaLevels);

        // RGB Look-Up Tables: Maps 0-255 input to quantized 0-255 output
        // This eliminates division/multiplication in the inner loop.
        int[] lutR = new int[256];
        int[] lutG = new int[256];
        int[] lutB = new int[256];

        if (rgbLevels >= 256) {
            // If 8 bits, identity mapping
            for (int i = 0; i < 256; i++) {
                lutR[i] = i; lutG[i] = i; lutB[i] = i;
            }
        } else {
            int step = 255 / (rgbLevels - 1);
            int offset = (step / 2) + 1;
            int maxIdx = rgbLevels - 1;

            for (int v = 0; v < 256; v++) {
                int idx = (v + offset) / step;
                if (idx > maxIdx) idx = maxIdx;
                int qv = idx * step;
                if (idx == maxIdx) qv = 255; // Ensure top band is max

                // Since R, G, B use the same levels/step, we can reuse the logic.
                // Note: R, G, B are independent channels, so they share the same LUT values.
                // We just populate three arrays for clarity, or we could use one and apply to all.
                // Let's use one LUT for all RGB to save memory/cache misses?
                // Actually, using one array is faster for cache. Let's just use 'lutR' for all and alias the others?
                // No, to keep it simple and cache-friendly, we'll compute one LUT and use it for R, G, B.
                lutR[v] = qv;
            }
            // Alias for G and B to avoid duplicate computation
            lutG = lutR;
            lutB = lutR;
        }

        // Alpha Pre-computation
        int aStep = (aLevels > 1) ? (255 / (aLevels - 1)) : 1;
        int aMaxIdx = aLevels - 1;
        int aRoundOffset = (aLevels > 1) ? (aStep / 2) + 1 : 0;

        // Bayer Matrix for Dithering (4x4)
        // Values: -8 to +7
        // Pre-computed offsets: index = (y&3)*4 + (x&3)
        // 0: -8, 1: 0, 2: -6, 3: 2, 4: 4, 5: -4, 6: 6, 7: -2, 8: -5, 9: 3, 10: -7, 11: 1, 12: 7, 13: -1, 14: 5, 15: -3
        // Wait, let's calculate from the original matrix to be safe:
        // {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5}
        // Offsets: value - 8
        int[] bayerOffsets = {
            -8, 0, -6, 2,
            4, -4, 6, -2,
            -5, 3, -7, 1,
            7, -1, 5, -3
        };

        // --- 2. Hot Loop ---
        boolean isAlphaBinary = (aLevels <= 1);
        int minAlphaForBright = (aLevels > 2) ? aStep : 1; // Used in the bright check

        for (int i = 0; i < len; i++) {
            int p = pixels[i];

            // Unpack channels
            int a = (p >>> 24) & 0xFF;
            int r = (p >> 16) & 0xFF;
            int g = (p >> 8) & 0xFF;
            int b = p & 0xFF;

            // --- STEP 1: Quantize RGB via LUT (Very Fast) ---
            int qR = lutR[r];
            int qG = lutG[g];
            int qB = lutB[b];

            // Luminance approximation: (R*77 + G*150 + B*29) >> 8
            int luminance = (qR * 77 + qG * 150 + qB * 29) >> 8;

            // --- STEP 2: Smart Alpha Quantization ---
            int qAlpha;

            if (isAlphaBinary) {
                // Hard on/off
                qAlpha = (a > 127 || luminance > 128) ? 255 : 0;
            } else {
                // Pseudo-spatial dithering
                int x = i & 255;
                int y = i >>> 8;
                int ditherIdx = (y & 3) * 4 + (x & 3);
                int ditherOffset = bayerOffsets[ditherIdx];

                int adjustedAlpha = a + ditherOffset;

                // Clamp
                if (adjustedAlpha < 0) adjustedAlpha = 0;
                else if (adjustedAlpha > 255) adjustedAlpha = 255;

                // Quantize
                int idx = (adjustedAlpha + aRoundOffset) / aStep;

                // Clamp idx
                if (idx < 0) idx = 0;
                else if (idx > aMaxIdx) idx = aMaxIdx;

                qAlpha = idx * aStep;

                // Force max to 255
                if (idx == aMaxIdx) qAlpha = 255;

                // Critical: Prevent bright colors from dithering to zero/low
                if (luminance > 200 && qAlpha < minAlphaForBright) {
                    qAlpha = minAlphaForBright;
                }
            }

            // --- STEP 3: Final Reconstruction ---
            if (qAlpha == 0) {
                out[i] = 0;
            } else {
                out[i] = (qAlpha << 24) | (qR << 16) | (qG << 8) | qB;
            }

            // Update input in-place
            pixels[i] = out[i];
        }

        return out;
    }


    private static void blurPassHorizontal(final int[] in, final int[] out, final int width, final int height, final int radius) {
        final float scale = 1.0f / (radius * 2 + 1);

        for (int y = 0; y < height; y++) {
            float sumRed = 0;
            float sumGreen = 0;
            float sumBlue = 0;
            float sumAlpha = 0;

            for (int i = -radius; i <= radius; i++) {
                final int rgb = in[y * width + clamp(i, 0, width - 1)];
                sumAlpha += Color.alphaValue(rgb);
                sumRed += Color.redValue(rgb);
                sumGreen += Color.greenValue(rgb);
                sumBlue += Color.blueValue(rgb);
            }

            for (int x = 0; x < width; x++) {
                out[y * width + x] = ((int) (sumAlpha * scale) << 24)
                                     | ((int) (sumRed * scale) << 16)
                                     | ((int) (sumGreen * scale) << 8)
                                     | (int) (sumBlue * scale);

                final int right = in[y * width + Math.min(width - 1, x + radius + 1)];
                final int left = in[y * width + Math.max(0, x - radius)];

                sumAlpha += Color.alphaValue(right) - Color.alphaValue(left);
                sumRed += Color.redValue(right) - Color.redValue(left);
                sumGreen += Color.greenValue(right) - Color.greenValue(left);
                sumBlue += Color.blueValue(right) - Color.blueValue(left);
            }
        }
    }


    private static void blurPassVertical(final int[] in, final int[] out, final int width, final int height, final int radius) {
        final float scale = 1.0f / (radius * 2 + 1);

        for (int y = 0; y < height; y++) {
            float sumRed = 0;
            float sumGreen = 0;
            float sumBlue = 0;
            float sumAlpha = 0;

            for (int i = -radius; i <= radius; i++) {
                final int rgb = in[y + Math.max(0, clamp(i, 0, height - 1)) * height];
                sumAlpha += Color.alphaValue(rgb);
                sumRed += Color.redValue(rgb);
                sumGreen += Color.greenValue(rgb);
                sumBlue += Color.blueValue(rgb);
            }

            for (int x = 0; x < width; x++) {
                out[y + x * height] = ((int) (sumAlpha * scale) << 24)
                                      | ((int) (sumRed * scale) << 16)
                                      | ((int) (sumGreen * scale) << 8)
                                      | (int) (sumBlue * scale);

                final int over = in[y + Math.min(width - 1, x + radius + 1) * height];
                final int below = in[y + Math.max(0, x - radius) * height];

                sumAlpha += (float) Color.alphaValue(over) - (float) Color.alphaValue(below);
                sumRed += (float) Color.redValue(over) - (float) Color.redValue(below);
                sumGreen += (float) Color.greenValue(over) - (float) Color.greenValue(below);
                sumBlue += (float) Color.blueValue(over) - (float) Color.blueValue(below);
            }
        }
    }

    private static int[] getPixelValues(final BufferedImage image) {
        return ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
    }
}
