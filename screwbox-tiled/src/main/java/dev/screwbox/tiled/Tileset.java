package dev.screwbox.tiled;

import dev.screwbox.core.Duration;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Frame;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.Size;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.utils.Validate;
import dev.screwbox.tiled.internal.FrameEntity;
import dev.screwbox.tiled.internal.TileEntity;
import dev.screwbox.tiled.internal.TilesetEntity;

import java.awt.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Collections.unmodifiableList;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class Tileset implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<Integer, Sprite> spritesById = new HashMap<>();
    private final Map<Integer, String> typesById = new HashMap<>();
    private final Map<String, Sprite> spritesByName = new HashMap<>();
    private final List<Sprite> allSprites = new ArrayList<>();

    /**
     * Creates a {@link Tileset} from the specified resource file.
     *
     * @param fileName name of the resource file.
     * @return created {@link Tileset}
     */
    public static Tileset fromJson(final String fileName) {
        final var tilesetEntity = TilesetEntity.load(fileName);
        return new Tileset(tilesetEntity);
    }

    private Tileset() {

    }

    private Tileset(final TilesetEntity tilesetEntity) {
        this(List.of(tilesetEntity));
    }

    Tileset(final List<TilesetEntity> tilesetEntities) {
        for (final TilesetEntity tilesetEntity : tilesetEntities) {
            addTilesToTileset(tilesetEntity);
        }
    }

    private void addTilesToTileset(final TilesetEntity tilesetEntity) {
        final String imageFileName = tilesetEntity.image();
        final Frame frame = Frame.fromFile(imageFileName);
        int localId = 0;

        // Read static images
        for (int y = 0; y < tilesetEntity.imageheight(); y += tilesetEntity.tileheight()) {
            for (int x = 0; x < tilesetEntity.imagewidth(); x += tilesetEntity.tilewidth()) {
                final Offset imageOffset = Offset.at(x, y);
                final Size imageSize = Size.of(tilesetEntity.tilewidth(), tilesetEntity.tileheight());
                final Frame subFrame = frame.extract(imageOffset, imageSize);
                final Sprite sprite = new Sprite(subFrame);
                addSprite(tilesetEntity.firstgid() + localId, sprite);
                localId++;
            }
        }

        for (final TileEntity tileEntity : tilesetEntity.tiles()) {
            // read animated images and properties
            final List<Frame> frames = new ArrayList<>();
            for (final FrameEntity frameEntity : tileEntity.animation()) {
                final Image currentImage = findById(tilesetEntity.firstgid() + frameEntity.tileid()).singleFrame()
                    .image();
                frames.add(new Frame(currentImage, Duration.ofMillis(frameEntity.duration())));
            }
            final int actualId = tilesetEntity.firstgid() + tileEntity.id();
            if (!frames.isEmpty()) {
                final Sprite animatedSprite = new Sprite(frames);
                addSprite(actualId, animatedSprite);
            }
            if (nonNull(tileEntity.type())) {
                typesById.put(actualId, tileEntity.type());
                addNameToSprite(actualId, tileEntity.type());
            }
        }
    }

    void addSprite(final int id, final Sprite sprite) {
        spritesById.put(id, sprite);
        allSprites.add(sprite);
    }

    public Sprite findById(final int id) {
        final Sprite sprite = spritesById.get(id);
        Validate.isFalse(isNull(sprite), "sprite not found: " + id);
        return sprite;
    }

    public int spriteCount() {
        return spritesById.size();
    }

    /**
     * Returns the sprite by the specified name.
     */
    public Sprite findByName(final String name) {
        final Sprite sprite = spritesByName.get(name);
        Validate.isFalse(isNull(sprite), "sprite not found: " + name);
        return sprite;
    }

    /**
     * Returns the sprite by the name of the enum value provided. Does not use enum name itself.
     *
     * @since 3.45.0
     */
    public <T extends Enum<?>> Sprite findByName(final T enumeration) {
        return findByName(enumeration.name());
    }

    public void addNameToSprite(final int id, final String name) {
        spritesByName.put(name, findById(id));
    }

    /**
     * Returns all {@link Sprite}s of this {@link Tileset}.
     *
     * @return all {@link Sprite}s
     */
    public List<Sprite> all() {
        return unmodifiableList(allSprites);
    }

    /**
     * Returns a single {@link Sprite} from the {@link Tileset}.
     * This only works with {@link Tileset}s containing exactly one {@link Sprite}.
     *
     * @return the only {@link Sprite} in this {@link Tileset}
     */
    public Sprite single() {
        if (spriteCount() != 1) {
            throw new IllegalStateException("tileset has not exactly one sprite");
        }
        return allSprites.getFirst();

    }

    /**
     * Returns the first {@link Sprite} of a {@link Tileset} directly from a file.
     *
     * @param fileName name of the Tileset file
     * @see #spriteFromJson(String, String)
     */
    public static Sprite spriteFromJson(final String fileName) {
        return fromJson(fileName).first();
    }

    /**
     * Returns a named {@link Sprite} directly from a {@link Tileset}.
     *
     * @param fileName name of the Tileset file
     * @param name     name of the {@link Sprite} inside the file.
     * @see #spriteFromJson(String)
     */
    public static Sprite spriteFromJson(final String fileName, final String name) {
        return fromJson(fileName).findByName(name);
    }

    /**
     * Returns the first {@link Sprite} of a {@link Tileset} directly from a file
     * wrapped as {@link Asset}.
     *
     * @param fileName name of the Tileset file
     * @see #spriteAssetFromJson(String, String)
     */
    public static Asset<Sprite> spriteAssetFromJson(final String fileName) {
        return Asset.asset(() -> spriteFromJson(fileName));
    }

    /**
     * Returns the first {@link Sprite} of a {@link Tileset} directly from a file
     * wrapped as {@link Asset}.
     *
     * @param fileName name of the {@link Tileset} file
     * @param name     name of the sprite within the {@link Tileset}
     * @see #spriteAssetFromJson(String)
     */
    public static Asset<Sprite> spriteAssetFromJson(final String fileName, final String name) {
        return Asset.asset(() -> spriteFromJson(fileName, name));
    }

    /**
     * Returns the first {@link Sprite} from the {@link Tileset}. Raises an
     * {@link IllegalStateException} when there is no {@link Sprite} in the
     * {@link Tileset}.
     */
    public Sprite first() {
        if (spriteCount() == 0) {
            throw new IllegalStateException("tileset has no sprite");
        }
        return allSprites.getFirst();
    }

    /**
     * Removes all {@link Sprite}s from the {@link Tileset}.
     */
    public void clear() {
        spritesById.clear();
        spritesByName.clear();
        allSprites.clear();
    }

    /**
     * Returns the type property of the tile with the specified id.
     *
     * @since 3.42.0
     */
    public String findType(final int id) {
        return typesById.get(id);
    }

    /**
     * Returns a new tileset with updated colores.
     *
     * @since 3.44.0
     */
    public Tileset replaceColor(final Color oldColor, final Color newColor) {
        final var recoloredTileset = new Tileset();

        final Map<Sprite, Sprite> lookupMap = new HashMap<>();
        for (final Sprite sprite : allSprites) {
            var recoloredSprite = sprite.replaceColor(oldColor, newColor);
            recoloredTileset.allSprites.add(recoloredSprite);
            lookupMap.put(sprite, recoloredSprite);
        }

        for (final var entry : spritesById.entrySet()) {
            recoloredTileset.spritesById.put(entry.getKey(), lookupMap.get(entry.getValue()));
        }

        for (final var entry : spritesByName.entrySet()) {
            recoloredTileset.spritesByName.put(entry.getKey(), lookupMap.get(entry.getValue()));
        }

        recoloredTileset.typesById.putAll(typesById);
        return recoloredTileset;
    }
}