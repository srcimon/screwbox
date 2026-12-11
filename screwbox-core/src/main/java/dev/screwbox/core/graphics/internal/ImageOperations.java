package dev.screwbox.core.graphics.internal;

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
//        blurPassHorizontal(pixels, temp, image.getWidth(), image.getHeight(), radius);
//        blurPassVertical(temp, pixels, image.getHeight(), image.getWidth(), radius);
        quantizeRetroStyle(pixels, 4, 8);
    }

    public static VolatileImage createVolatileImage(final Size size) {
        return GRAPHICS_CONFIGURATION.createCompatibleVolatileImage(size.width(), size.height());
    }

    public static int[] quantizeRetroStyle(int[] pixels, int rgbBits, int alphaLevels) {
        if (pixels == null) return null;

        int rgbLevels = 1 << clamp(rgbBits, 1, 8); // e.g., 4 bits = 16 levels per channel
        int[] out = new int[pixels.length];

        // For retro feel, we often use very few alpha levels (e.g., 4 or 8 steps)
        // e.g., alphaLevels = 4 means: 0%, 33%, 66%, 100%
        int aLevels = clamp(alphaLevels, 1, 256);

        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int a = (p >>> 24) & 0xFF;
            int r = (p >> 16) & 0xFF;
            int g = (p >> 8) & 0xFF;
            int b = p & 0xFF;

            // 1. Quantize Alpha into discrete retro bands
            // Example: If aLevels=4, alpha becomes 0, 85, 170, 255
            int qAlpha = quantizeAlpha(a, aLevels);

            // 2. Only quantize RGB if alpha is "visible enough"
            // In retro games, semi-transparent objects often just show the background
            // or use a fixed dither pattern. Here we use a threshold.
            if (qAlpha > 0) {
                // Quantize RGB to low-bit depth (e.g., 4 bits = 16 shades per channel)
                int qR = quantizeChannel(r, rgbLevels);
                int qG = quantizeChannel(g, rgbLevels);
                int qB = quantizeChannel(b, rgbLevels);

                out[i] = (qAlpha << 24) | (qR << 16) | (qG << 8) | qB;
            } else {
                // Fully transparent -> keep as fully transparent
                out[i] = 0x00000000;
            }

            pixels[i] = out[i]; // In-place update
        }
        return out;
    }

    // Helper: Quantize Alpha into N discrete steps
    private static int quantizeAlpha(int alpha, int levels) {
        if (levels <= 1) return alpha > 0 ? 255 : 0;
        if (levels >= 256) return alpha;

        // Map 0-255 to 0-(levels-1) and back to 0-255
        int step = 255 / (levels - 1);
        int idx = (int) Math.round((float) alpha / step);
        idx = clamp(idx, 0, levels - 1);
        return idx * step;
    }

    // Reuse your existing quantizeChannel
    private static int quantizeChannel(int value, int levels) {
        int v = clamp(value, 0, 255);
        if (levels >= 256) return v;
        if (levels <= 1) return 0;
        int level = Math.round((float) v * (levels - 1.0f) / 255.0f);
        level = clamp(level, 0, levels - 1);
        return Math.round((float) level * 255.0f / (levels - 1.0f));
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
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

    public static int[] quantizeToPalette(int[] pixels, int[] palette) {
        int[] out = new int[pixels.length];
        for (int i=0; i<pixels.length; i++) {
            int p = pixels[i];
            int ar = (p >> 16) & 0xFF, ag = (p >> 8) & 0xFF, ab = p & 0xFF, aa = (p >>> 24) & 0xFF;
            int best = 0, bestDist = Integer.MAX_VALUE;
            for (int j=0; j<palette.length; j++) {
                int cp = palette[j];
                int pr = (cp >> 16) & 0xFF, pg = (cp >> 8) & 0xFF, pb = cp & 0xFF, pa = (cp >>> 24) & 0xFF;
                int dr = ar - pr, dg = ag - pg, db = ab - pb, da = aa - pa;
                int dist = dr*dr + dg*dg + db*db + da*da; // or ignore alpha
                if (dist < bestDist) { bestDist=dist; best=j; }
            }
            out[i] = palette[best];
        }
        return out;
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
