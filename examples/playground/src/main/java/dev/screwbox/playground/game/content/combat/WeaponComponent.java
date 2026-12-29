package dev.screwbox.playground.game.content.combat;

import dev.screwbox.core.Angle;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.audio.Sound;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.shader.RotationShader;
import dev.screwbox.core.utils.Scheduler;
import dev.screwbox.tiled.Tileset;

import java.util.List;

public class WeaponComponent implements Component {
    //TODO use asset loading
    public Sprite weaponSprite = Tileset.spriteFromJson("tilesets/weapons.json", "handgun");
    public Sprite shotSprite = Tileset.spriteFromJson("tilesets/weapons.json", "handgun-shot").compileShader(new RotationShader());
    public List<Sprite> impactSprites = List.of(
        Tileset.spriteFromJson("tilesets/weapons.json", "handgun-impact-1"),
        Tileset.spriteFromJson("tilesets/weapons.json", "handgun-impact-2"),
        Tileset.spriteFromJson("tilesets/weapons.json", "handgun-impact-3"),
        Tileset.spriteFromJson("tilesets/weapons.json", "handgun-impact-4")
    );//TODO Find multipleByName

    public Asset<Sound> sound = Sound.assetFromFile("sounds/handgun.wav");
    public Asset<Sound> dissolveSound = Sound.assetFromFile("sounds/dissolve.wav");
    public int drawOrder;
    public boolean isReady = true;
    public boolean isLoaded = false;
    public Angle direction = Angle.degrees(90);
    public Scheduler reloadScheduler = Scheduler.ofMillis(800);
    public int ammo = 40;//TODO Use
    public int maxAmmo = 80;//TODO Use
    public double length = 8;
}
