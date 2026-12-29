package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;

import java.util.function.Predicate;

public enum PickupAvailability {

    NOT_FULL_ON_AMMO(player -> {
        final var weapon = player.get(WeaponComponent.class);
        return weapon.ammo < weapon.maxAmmo;
    }),
    HEALTH_IS_MISSING(player -> !player.get(HealthComponent.class).health.isMax());

    private final Predicate<Entity> condition;

    PickupAvailability(final Predicate<Entity> condition) {
        this.condition = condition;
    }

    public boolean canBePickedUp(final Entity player) {
        return condition.test(player);
    }
}
