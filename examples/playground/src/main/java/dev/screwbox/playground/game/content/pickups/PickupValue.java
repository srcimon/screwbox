package dev.screwbox.playground.game.content.pickups;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;

import java.util.function.Predicate;

public enum PickupValue {

    HEAVILY_HURT(player -> player.get(HealthComponent.class).health.value() < 0.5),
    NEARLY_OUT_OF_AMMO(player -> player.get(WeaponComponent.class).amuniation < 10);

    private final Predicate<Entity> condition;

    PickupValue(final Predicate<Entity> condition) {
        this.condition = condition;
    }

    public boolean hasValue(Entity entity) {
        return condition.test(entity);
    }
}
