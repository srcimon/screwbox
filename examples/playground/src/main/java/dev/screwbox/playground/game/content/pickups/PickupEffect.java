package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;

import java.util.function.Consumer;

public enum PickupEffect {

    INCREASE_HEALTH(player -> {
        final var health = player.get(HealthComponent.class);
        health.health = health.health.add(0.34);
    }),
    INCREASE_AMMO(player -> {
        final var weapon = player.get(WeaponComponent.class);
        weapon.ammo = Math.min(weapon.maxAmmo, weapon.ammo + 20);//TODO fixup inventory
    });

    private final Consumer<Entity> action;

    PickupEffect(final Consumer<Entity> action) {
        this.action = action;
    }

    public void apply(final Entity player) {
        action.accept(player);
    }
}
