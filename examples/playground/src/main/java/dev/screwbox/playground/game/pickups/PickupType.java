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
        },
        player -> player.get(HealthComponent.class).health.value() < 0.5
    );

    private final Predicate<Entity> canPickup;
    private final Consumer<Entity> pickup;
    private final Predicate<Entity> isValuable;

    PickupType(final Predicate<Entity> canPickup, final Consumer<Entity> pickup, final Predicate<Entity> isValuable) {
        this.canPickup = canPickup;
        this.pickup = pickup;
        this.isValuable = isValuable;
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
}
