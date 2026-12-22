package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Angle;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.utils.Scheduler;
import dev.screwbox.tiled.Tileset;

public class EquippedWeaponComponent implements Component {

    public Sprite sprite = Tileset.spriteFromJson("tilesets/weapons.json", "handgun");
    public Sprite shot = Tileset.spriteFromJson("tilesets/weapons.json", "handgun-shot");
    public int drawOrder;
    public boolean isReady = true;
    public Angle direction = Angle.degrees(90);
    public Scheduler reloadScheduler = Scheduler.ofMillis(900);
    public int amuniation = 999999;//TODO Use
    public double length = 8;
}
