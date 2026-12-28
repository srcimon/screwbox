package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;

import java.util.function.Consumer;
import java.util.function.Predicate;

public enum PickupType {

    HEALTH(
        player -> player.get(HealthComponent.class).health.value() < 0.5),
    AMMO(
        player -> player.get(WeaponComponent.class).amuniation < 10);

    private final Predicate<Entity> isValuable;

    PickupType( final Predicate<Entity> isValuable) {
        this.isValuable = isValuable;
    }

    public boolean isValueableFor(final Entity entity) {
        return isValuable.test(entity);
    }
}
