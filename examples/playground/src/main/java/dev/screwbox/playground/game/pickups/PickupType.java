package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.audio.Sound;
import dev.screwbox.core.audio.SoundBundle;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.teams.combat.WeaponComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

import java.util.function.Consumer;
import java.util.function.Predicate;

public enum PickupType {

    HEALTH(
        player -> !player.get(HealthComponent.class).health.isMax(),
        player -> {
            final var health = player.get(HealthComponent.class);
            health.health = health.health.add(0.34);
        },
        player -> player.get(HealthComponent.class).health.value() < 0.5,
        SoundBundle.PLING.asset()
    ),
    AMMO(
        player -> true,
        player -> {
            final var weapon = player.get(WeaponComponent.class);
            weapon.amuniation += 20;//TODO fixup inventory
        },
        player -> player.get(WeaponComponent.class).amuniation < 10,
        SoundBundle.PLING.asset());

    private final Predicate<Entity> canPickup;
    private final Consumer<Entity> pickup;
    private final Predicate<Entity> isValuable;
    private final Asset<Sound> sound;

    PickupType(final Predicate<Entity> canPickup, final Consumer<Entity> pickup, final Predicate<Entity> isValuable, final Asset<Sound> sound) {
        this.canPickup = canPickup;
        this.pickup = pickup;
        this.isValuable = isValuable;
        this.sound = sound;
    }

    public boolean isValueableFor(final Entity entity) {
        return isValuable.test(entity);
    }

    public boolean canBePickedUpBy(final Entity player) {
        return canPickup.test(player);
    }

    public void getPickedUpBy(final Entity player) {
        pickup.accept(player);
    }

    public Asset<Sound> sound() {
        return sound;
    }
}
