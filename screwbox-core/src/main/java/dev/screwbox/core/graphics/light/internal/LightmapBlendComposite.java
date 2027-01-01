package dev.screwbox.core.graphics.light.internal;

import dev.screwbox.core.Percent;
import dev.screwbox.core.graphics.Color;

import java.awt.*;
import java.awt.image.ColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

/**
 * Tries to preserve colors to improve visuals of merged colored light sources.
 */
public class LightmapBlendComposite implements Composite, CompositeContext {

    private final int extraAlphaFixed;

    private static final ThreadLocal<int[]> SRC_BUFFER = ThreadLocal.withInitial(() -> new int[0]);
    private static final ThreadLocal<int[]> DST_BUFFER = ThreadLocal.withInitial(() -> new int[0]);

    public LightmapBlendComposite(final Percent alpha) {
        this.extraAlphaFixed = Math.round((float) alpha.rangeValue(0,256));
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
        final int width = Math.min(src.getWidth(), dstIn.getWidth());
        final int height = Math.min(src.getHeight(), dstIn.getHeight());
        final int totalPixels = width * height;

        int[] sourcePixel = SRC_BUFFER.get();
        int[] destinationPixel = DST_BUFFER.get();

        if (sourcePixel.length < totalPixels) {
            sourcePixel = new int[totalPixels];
            destinationPixel = new int[totalPixels];
            SRC_BUFFER.set(sourcePixel);
            DST_BUFFER.set(destinationPixel);
        }

        src.getDataElements(0, 0, width, height, sourcePixel);
        dstIn.getDataElements(0, 0, width, height, destinationPixel);

        for (int i = 0; i < totalPixels; i++) {
            final int srcPixel = sourcePixel[i];

            final int aSrc = (srcPixel >>> 24) & 0xFF;
            if (aSrc != 0) {
                destinationPixel[i] = calculatePixelRgb(srcPixel, aSrc, destinationPixel[i]);
            }
        }

        dstOut.setDataElements(0, 0, width, height, destinationPixel);
    }

    private int calculatePixelRgb(final int srcPixel, final int aSrc, final int dstPixel) {
        final int rSrc = (srcPixel >>> 16) & 0xFF;
        final int gSrc = (srcPixel >>> 8) & 0xFF;
        final int bSrc = srcPixel & 0xFF;

        final int aDst = (dstPixel >>> 24) & 0xFF;
        final int rDst = (dstPixel >>> 16) & 0xFF;
        final int gDst = (dstPixel >>> 8) & 0xFF;
        final int bDst = dstPixel & 0xFF;

        final int alphaFactor = aSrc * extraAlphaFixed;
        final int dimmedRSrc = (rSrc * alphaFactor) >>> 16;
        final int dimmedGSrc = (gSrc * alphaFactor) >>> 16;
        final int dimmedBSrc = (bSrc * alphaFactor) >>> 16;

        if ((dimmedRSrc | dimmedGSrc | dimmedBSrc) == 0) {
            final int alpha = Math.max(aDst, alphaFactor >>> 8);
            return (alpha << 24) | (dstPixel & 0x00FFFFFF);
        }

        final int maxColor = Math.max(rSrc, Math.max(gSrc, bSrc));
        final int minColor = Math.min(rSrc, Math.min(gSrc, bSrc));

        final int saturation = (maxColor == 0) ? 0 : ((maxColor - minColor) << 8) / maxColor;

        final int addR = Math.min(255, rDst + dimmedRSrc);
        final int addG = Math.min(255, gDst + dimmedGSrc);
        final int addB = Math.min(255, bDst + dimmedBSrc);

        final int screenR = 255 - (((255 - rDst) * (255 - dimmedRSrc) + 255) >>> 8);
        final int screenG = 255 - (((255 - gDst) * (255 - dimmedGSrc) + 255) >>> 8);
        final int screenB = 255 - (((255 - bDst) * (255 - dimmedBSrc) + 255) >>> 8);

        final int r = Color.clampRgbRange(addR + ((saturation * (screenR - addR)) >> 8));
        final int g = Color.clampRgbRange(addG + ((saturation * (screenG - addG)) >> 8));
        final int b = Color.clampRgbRange(addB + ((saturation * (screenB - addB)) >> 8));

        final int alpha = Math.max(aDst, alphaFactor >>> 8);

        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }
}