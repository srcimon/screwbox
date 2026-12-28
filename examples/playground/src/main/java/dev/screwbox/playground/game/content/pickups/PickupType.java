package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;

import java.util.function.Consumer;
import java.util.function.Predicate;

public enum PickupType {

    HEALTH(
        player -> {
            final var health = player.get(HealthComponent.class);
            health.health = health.health.add(0.34);
        },
        player -> player.get(HealthComponent.class).health.value() < 0.5),
    AMMO(
        player -> {
            final var weapon = player.get(WeaponComponent.class);
            weapon.amuniation += 20;//TODO fixup inventory
        },
        player -> player.get(WeaponComponent.class).amuniation < 10);

    private final Consumer<Entity> pickup;
    private final Predicate<Entity> isValuable;

    PickupType(final Consumer<Entity> pickup, final Predicate<Entity> isValuable) {
        this.pickup = pickup;
        this.isValuable = isValuable;
    }

    public boolean isValueableFor(final Entity entity) {
        return isValuable.test(entity);
    }

    public void getPickedUpBy(final Entity player) {
        pickup.accept(player);
    }
}
