package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.teams.health.HealthComponent;

import java.util.function.Consumer;
import java.util.function.Predicate;

//TODO make record(condition, effect, sound, onPickupEffect, onRespawnEffect)
public enum PickupType {

    HEALTH(
        player -> !player.get(HealthComponent.class).health.isMax(),
        player -> {
            final var health = player.get(HealthComponent.class);
            health.health = health.health.add(0.34);
        }
    );

    private final Predicate<Entity> canPickup;
    private final Consumer<Entity> pickup;

    PickupType(final Predicate<Entity> canPickup, final Consumer<Entity> pickup) {
        this.canPickup = canPickup;
        this.pickup = pickup;
    }

    public boolean canBePickedUpBy(final Entity player) {
        return canPickup.test(player);
    }

    public void getPickedUpBy(final Entity player) {
        pickup.accept(player);
    }
}
