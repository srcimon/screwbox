package dev.screwbox.core.graphics;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Percent;
import dev.screwbox.core.Time;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.graphics.internal.DefaultCanvas;
import dev.screwbox.core.graphics.internal.ImageOperations;
import dev.screwbox.core.graphics.internal.ImageStore;
import dev.screwbox.core.graphics.internal.filter.ReplaceColorFilter;
import dev.screwbox.core.graphics.internal.renderer.DefaultRenderer;
import dev.screwbox.core.graphics.internal.renderer.FirewallRenderer;
import dev.screwbox.core.scenes.Scene;
import dev.screwbox.core.utils.Cache;
import dev.screwbox.core.utils.Resources;
import dev.screwbox.core.utils.Validate;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.requireNonNull;

/**
 * Represents a single image within a {@link Sprite}. Every {@link Frame} also contains the {@link Duration} of it's
 * visibility within the {@link Sprite}.
 */
public final class Frame implements Serializable, Sizeable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final Frame INVISIBLE = new Frame(ImageOperations.createImage(Size.square(1)));
    private final Cache<Offset, Color> colorCache = new Cache<>();
    private static final int SHADER_CACHE_LIMIT = 100;

    private final Duration duration;
    private final ImageStore imageStorage;

    private final Cache<String, BufferedImage> shaderCache = new Cache<>();

    /**
     * Returns an invisible {@link Frame}.
     */
    public static Frame invisible() {
        return INVISIBLE;
    }

    /**
     * Returns a {@link Frame} from the given {@link Image}.
     */
    public static Frame fromImage(final Image image) {
        return new Frame(image);
    }

    /**
     * Returns a {@link Frame} created from a file.
     */
    public static Frame fromFile(final String fileName) {
        final byte[] imageData = Resources.loadBinary(fileName);
        try (var inputStream = new ByteArrayInputStream(imageData)) {
            final var image = ImageIO.read(inputStream);
            Validate.isFalse(isNull(image), "image cannot be read: " + fileName);
            final var normalizedImage = ImageOperations.cloneImage(image);
            return new Frame(normalizedImage);
        } catch (final IOException e) {
            throw new IllegalArgumentException("error while reading image: " + fileName, e);
        }
    }

    private Frame(final Image image) {
        this(image, Duration.none());
    }

    public Frame(final Image image, final Duration duration) {
        this.imageStorage = new ImageStore(image);
        this.duration = duration;
    }

    public Frame(final ImageStore store, final Duration duration) {
        this.imageStorage = store;
        this.duration = duration;
    }

    /**
     * Creates a new empty (transparent) instance with the specified size.
     *
     * @since 3.10.0
     */
    public static Frame empty(final Size size) {
        Objects.requireNonNull(size, "size must not be null");
        return new Frame(ImageOperations.createImage(size));
    }

    /**
     * Returns a new {@link Frame} created from a sub image of this {@link Frame}.
     */
    public Frame extract(final Offset offset, final Size size) {
        Validate.isTrue(isAreaWithinFrame(offset, size), "specified area is out off frame bounds");
        final var image = ImageOperations.cloneImage(image(), size());
        final var subImage = image.getSubimage(offset.x(), offset.y(), size.width(), size.height());
        return new Frame(subImage, duration);
    }

    public BufferedImage image() {
        return imageStorage.image();
    }

    public Duration duration() {
        return duration;
    }

    /**
     * Returns the size of the frames {@link #image()}.
     */
    @Override
    public Size size() {
        return imageStorage.size();
    }

    /**
     * Returns the {@link Color} of the pixel at the given position.
     *
     * @throws IllegalArgumentException when position is out of bounds.
     * @see #colorAt(int, int)
     */
    public Color colorAt(final Offset offset) {
        return colorCache.getOrElse(offset, () -> {
            Validate.isTrue(new ScreenBounds(size()).contains(offset), "position is out of bounds: %d:%d".formatted(offset.x(), offset.y()));
            final int rgb = imageStorage.image().getRGB(offset.x(), offset.y());
            final java.awt.Color awtColor = new java.awt.Color(rgb, true);
            final Percent opacity = Percent.of(awtColor.getAlpha() / 255.0);
            return Color.rgb(awtColor.getRed(), awtColor.getGreen(), awtColor.getBlue(), opacity);
        });
    }

    /**
     * Returns the {@link Color} of the pixel at the given position.
     *
     * @throws IllegalArgumentException when position is out of bounds.
     * @see #colorAt(Offset)
     */
    public Color colorAt(final int x, final int y) {
        return colorAt(Offset.at(x, y));
    }

    /**
     * Returns a new instance. The new {@link Frame}s old {@link Color} is replaced
     * with a new one. This method is quite slow.
     */
    public Frame replaceColor(final Color oldColor, final Color newColor) {
        final Image oldImage = imageStorage.image();
        final Image newImage = ImageOperations.applyFilter(oldImage, new ReplaceColorFilter(oldColor, newColor));
        return new Frame(newImage, duration);
    }

    /**
     * Returns a scaled version of the current {@link Frame}.
     */
    public Frame scaled(final double scale) {
        final int width = (int) (width() * scale);
        final int height = (int) (height() * scale);
        Validate.positive(width, "scaled image width is invalid");
        Validate.positive(height, "scaled image height is invalid");
        final var newImage = image().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new Frame(newImage, duration);
    }

    /**
     * Returns a new instance of a {@link Frame} without transparent pixels on the left and the right side.
     */
    public Frame cropHorizontal() {
        int minX = 0;
        int maxX = size().width() - 1;

        while (minX < maxX && hasOnlyTransparentPixelInColumn(minX)) {
            minX++;
        }

        while (maxX > minX && hasOnlyTransparentPixelInColumn(maxX)) {
            maxX--;
        }

        final var offset = Offset.at(minX, 0);
        final var target = Offset.at(maxX + 1, height());
        final var size = Size.definedBy(offset, target);
        return extract(offset, size);
    }

    /**
     * Checks if the other {@link Frame} has identical pixels. Will be false when size differs.
     *
     * @since 3.9.0
     */
    public boolean hasIdenticalPixels(final Frame other) {
        return hasIdenticalPixels(other, Percent.zero());
    }

    /**
     * Checks if the other {@link Frame} has identical pixels. Will be false when size differs.
     * Can specify the max offset that is tolerated.
     *
     * @since 3.27.0
     */
    public boolean hasIdenticalPixels(final Frame other, final Percent maxOffset) {
        if (!size().equals(other.size())) {
            return false;
        }
        for (final var offset : size().all()) {
            if (colorAt(offset).offsetTo(other.colorAt(offset)).value() > maxOffset.value()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns a list of all pixels that have a different color than the other {@link Frame}.
     */
    public List<Offset> listPixelDifferences(final Frame other) {
        if (!size().equals(other.size())) {
            throw new IllegalArgumentException("other frame must have identical size to compare pixels");
        }
        final var distinct = new ArrayList<Offset>();
        for (final var offset : size().all()) {
            if (!colorAt(offset).equals(other.colorAt(offset))) {
                distinct.add(offset);
            }
        }
        return distinct;
    }

    /**
     * Lists all distinct {@link Color colors} contained in this {@link Frame}.
     */
    public Set<Color> colors() {
        final Set<Color> colors = new HashSet<>();
        for (final var offset : size().all()) {
            colors.add(colorAt(offset));
        }
        return colors;
    }

    /**
     * Returns a new {@link Frame} with border of specified width and color.
     *
     * @since 2.15.0
     */
    public Frame addBorder(final int width, final Color color) {
        final var newImage = ImageOperations.addBorder(image(), width, color);
        return new Frame(newImage, duration);
    }

    /**
     * Exports the frame as png file at the specified location.
     *
     * @since 2.15.0
     */
    public void exportPng(final String fileName) {
        requireNonNull(fileName, "file name must not be null");
        final String exportName = fileName.endsWith(".png") ? fileName : fileName + ".png";
        try {
            ImageIO.write(ImageOperations.cloneImage(image()), "png", new File(exportName));
        } catch (final IOException e) {
            throw new IllegalStateException("could not export frame as png file: " + fileName, e);
        }
    }

    /**
     * Renders all shader images to increase game performance.
     * Should be called from {@link Scene#populate(Environment)}
     *
     * @see #compileShader(Shader)
     * @since 2.15.0
     */
    public void compileShader(final Supplier<ShaderSetup> shaderSetup) {
        compileShader(shaderSetup.get().shader());
    }

    /**
     * Renders all shader images to increase game performance.
     * Should be called from {@link Scene#populate(Environment)}
     *
     * @see #compileShader(Supplier)
     * @since 2.15.0
     */
    public void compileShader(final Shader shader) {
        if (!shader.isAnimated()) {
            shaderCache.getOrElse(shader.cacheKey(), () -> shader.apply(image(), null));
            return;
        }
        for (int i = 0; i < SHADER_CACHE_LIMIT; i++) {
            final String cacheKey = shader.cacheKey() + i;
            final var progress = Percent.of(i / (1.0 * (SHADER_CACHE_LIMIT - 1)));
            shaderCache.getOrElse(cacheKey, () -> shader.apply(image(), progress));
        }
    }

    /**
     * Returns {@code true} if the specified shader is compiled.
     *
     * @since 3.39.0
     */
    public boolean isShaderCompiled(final Supplier<ShaderSetup> shaderSetup) {
        return isShaderCompiled(shaderSetup.get().shader());
    }

    /**
     * Returns {@code true} if the specified shader is compiled.
     *
     * @since 3.39.0
     */
    public boolean isShaderCompiled(final Shader shader) {
        if (!shader.isAnimated()) {
            return shaderCache.get(shader.cacheKey()).isPresent();
        }
        for (int i = 0; i < SHADER_CACHE_LIMIT; i++) {
            final String cacheKey = shader.cacheKey() + i;
            if (shaderCache.get(cacheKey).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Clears all entries from the shader cache.
     *
     * @see #shaderCacheSize()
     * @since 2.15.0
     */
    public void invalidateShaderCache() {
        shaderCache.clear();
    }

    /**
     * Returns the number of entries in the shader cache.
     *
     * @see #invalidateShaderCache()
     * @since 2.15.0
     */
    public int shaderCacheSize() {
        return shaderCache.size();
    }

    /**
     * Returns the image of the {@link Frame} after applying {@link ShaderSetup} on the image.
     *
     * @param shaderSetup {@link ShaderSetup} used. is nullable
     * @param time        current time used to get the right image from animated shaders.
     * @since 2.15.0
     */
    public BufferedImage image(final ShaderSetup shaderSetup, final Time time) {
        if (isNull(shaderSetup)) {
            return image();
        }
        final long totalNanos = shaderSetup.duration().nanos();
        final var progress = isNull(shaderSetup.progress())
            ? Percent.of(((time.nanos() - shaderSetup.offset().nanos()) % totalNanos) / (1.0 * totalNanos))
            : shaderSetup.progress();
        final var easedProgress = shaderSetup.ease().applyOn(progress);
        final String cacheKey = calculateCacheKey(shaderSetup.shader(), easedProgress);
        return shaderCache.getOrElse(cacheKey, () -> shaderSetup.shader().apply(image(), easedProgress));
    }

    /**
     * Returns the distinct {@link Color colors} used in this {@link Frame}.
     *
     * @since 2.18.0
     */
    public Set<Color> colorPalette() {
        return size().all().stream().map(this::colorAt).collect(Collectors.toSet());
    }

    /**
     * Returns a {@link Canvas} for image within the {@link Frame}.
     * Can be used to draw directly on the {@link Frame} using the ScrewBox drawing api.
     * You can also prefer to create your own AWT image and just import it using {@link Frame#fromImage(Image)}.
     * <p>
     * Rendering tasks on this canvas will be executed in a sequential manner, disregarding the draw order specified in
     * options.
     * <p>
     * Be aware that drawing operations on the {@link Frame} will possibly invalidate previously created shader and color caches.
     * Call {@link #invalidateShaderCache()} and {@link #invalidateColorCache()} to avid side effects.
     *
     * @since 3.10.0
     */
    public Canvas canvas() {
        final var render = new DefaultRenderer();
        render.updateContext(() -> image().createGraphics());
        return new DefaultCanvas(new FirewallRenderer(render), new ScreenBounds(size()));
    }

    /**
     * Invalidates the cache used for {@link #colorAt(Offset) picking colors}.
     *
     * @since 3.20.0
     */
    public void invalidateColorCache() {
        colorCache.clear();
    }

    private String calculateCacheKey(final Shader shader, final Percent progress) {
        return shader.isAnimated()
            ? shader.cacheKey() + (int) (progress.value() * SHADER_CACHE_LIMIT)
            : shader.cacheKey();
    }

    private boolean hasOnlyTransparentPixelInColumn(final int x) {
        for (int y = 0; y < height(); y++) {
            if (!colorAt(x, y).equals(Color.TRANSPARENT)) {
                return false;
            }
        }
        return true;
    }

    private boolean isAreaWithinFrame(final Offset offset, final Size size) {
        return offset.x() >= 0 &&
               offset.y() >= 0 &&
               offset.x() + size.width() <= size().width() &&
               offset.y() + size.height() <= size().height();
    }
}