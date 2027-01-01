package dev.screwbox.core.graphics.light.internal;

import dev.screwbox.core.Percent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.MathUtil;

import java.awt.*;
import java.awt.image.ColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

/**
 * Tries to preserve colors to improve visuals of merged colored light sources.
 */
public class LightmapBlendComposite implements Composite, CompositeContext {

    // Precompute fixed-point scale (0 to 256) to eliminate floating-point math in the loop
    private final int extraAlphaFixed;

    // ThreadLocal buffers prevent GC spikes from allocating int[] on every tile/frame
    private static final ThreadLocal<int[]> SRC_BUFFER = ThreadLocal.withInitial(() -> new int[0]);
    private static final ThreadLocal<int[]> DST_BUFFER = ThreadLocal.withInitial(() -> new int[0]);

    public LightmapBlendComposite(final Percent alpha) {
        this.extraAlphaFixed = Math.round((float) alpha.value() * 256.0f);
    }

    @Override
    public CompositeContext createContext(final ColorModel srcColorModel, final ColorModel dstColorModel, final RenderingHints hints) {
        return this;
    }

    @Override
    public void dispose() {
        // NOP
    }

    @Override
    public void compose(final Raster src, final Raster dstIn, final WritableRaster dstOut) {
        if (extraAlphaFixed <= 0) {
            return; // Completely invisible light; skip entirely
        }

        final int width = Math.min(src.getWidth(), dstIn.getWidth());
        final int height = Math.min(src.getHeight(), dstIn.getHeight());
        final int totalPixels = width * height;

        int[] sourcePixels = SRC_BUFFER.get();
        int[] destinationPixels = DST_BUFFER.get();

        if (sourcePixels.length < totalPixels) {
            sourcePixels = new int[totalPixels];
            destinationPixels = new int[totalPixels];
            SRC_BUFFER.set(sourcePixels);
            DST_BUFFER.set(destinationPixels);
        }

        src.getDataElements(0, 0, width, height, sourcePixels);
        dstIn.getDataElements(0, 0, width, height, destinationPixels);

        for (int i = 0; i < totalPixels; i++) {
            final int srcPixel = sourcePixels[i];

            // FAST PATH: Skip transparent pixels immediately (~25-50% of a circle's bounding box)
            final int aSrc = (srcPixel >>> 24) & 0xFF;
            if (aSrc == 0) {
                continue;
            }

            destinationPixels[i] = calculatePixelRgb(srcPixel, aSrc, destinationPixels[i]);
        }

        dstOut.setDataElements(0, 0, width, height, destinationPixels);
    }

    private int calculatePixelRgb(final int srcPixel, final int aSrc, final int dstPixel) {
        // Direct bit-shifts avoid method call overhead in tight loops
        final int rSrc = (srcPixel >>> 16) & 0xFF;
        final int gSrc = (srcPixel >>> 8) & 0xFF;
        final int bSrc = srcPixel & 0xFF;

        final int aDst = (dstPixel >>> 24) & 0xFF;
        final int rDst = (dstPixel >>> 16) & 0xFF;
        final int gDst = (dstPixel >>> 8) & 0xFF;
        final int bDst = dstPixel & 0xFF;

        // Integer fixed-point math (0..65280 -> >> 16 gives 0..255)
        final int alphaFactor = aSrc * extraAlphaFixed;
        final int dimmedRSrc = (rSrc * alphaFactor) >>> 16;
        final int dimmedGSrc = (gSrc * alphaFactor) >>> 16;
        final int dimmedBSrc = (bSrc * alphaFactor) >>> 16;

        // If dimmed light contributes nothing, skip blending math
        if ((dimmedRSrc | dimmedGSrc | dimmedBSrc) == 0) {
            final int alpha = Math.max(aDst, alphaFactor >>> 8);
            return (alpha << 24) | (dstPixel & 0x00FFFFFF);
        }

        final int maxColor = Math.max(rSrc, Math.max(gSrc, bSrc));
        final int minColor = Math.min(rSrc, Math.min(gSrc, bSrc));

        // Fixed-point saturation (0..256)
        final int saturation = (maxColor == 0) ? 0 : ((maxColor - minColor) << 8) / maxColor;

        // Additive blend
        final int addR = Math.min(255, rDst + dimmedRSrc);
        final int addG = Math.min(255, gDst + dimmedGSrc);
        final int addB = Math.min(255, bDst + dimmedBSrc);

        // Screen blend (fast approximation: (x * y + 255) >> 8 avoids slow integer division)
        final int screenR = 255 - (((255 - rDst) * (255 - dimmedRSrc) + 255) >>> 8);
        final int screenG = 255 - (((255 - gDst) * (255 - dimmedGSrc) + 255) >>> 8);
        final int screenB = 255 - (((255 - bDst) * (255 - dimmedBSrc) + 255) >>> 8);

        // Interpolate between Additive and Screen using fixed-point saturation
        final int r = clamp(addR + ((saturation * (screenR - addR)) >> 8));
        final int g = clamp(addG + ((saturation * (screenG - addG)) >> 8));
        final int b = clamp(addB + ((saturation * (screenB - addB)) >> 8));

        final int alpha = Math.max(aDst, alphaFactor >>> 8);

        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    private static int clamp(final int val) {
        return val < 0 ? 0 : (val > 255 ? 255 : val);
    }
}