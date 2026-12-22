package dev.screwbox.core.graphics.shader;

import dev.screwbox.core.Percent;
import dev.screwbox.core.graphics.Shader;
import dev.screwbox.core.graphics.internal.ImageOperations;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Rotates image with progression.
 *
 * @since 3.44.0
 */
public class RotationShader extends Shader {

    public RotationShader() {
        super("RotationShader");
    }

    @Override
    public BufferedImage apply(final BufferedImage source, final Percent progress) {
        var clone = ImageOperations.createEmptyImageOfSameSize(source);
        var graphics = clone.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        final double angleInRadians = Math.toRadians(360.0 * progress.value());
        final int centerX = clone.getWidth() / 2;
        final int centerY = clone.getHeight() / 2;
        graphics.rotate(angleInRadians, centerX, centerY);
        graphics.drawImage(source, 0, 0, null);
        return clone;
    }
}