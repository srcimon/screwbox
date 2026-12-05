package dev.screwbox.playground.game.pickups;

import dev.screwbox.core.environment.Entity;

import java.util.function.Consumer;
import java.util.function.Predicate;

public record Pickup(Predicate<Entity> canPickup, Consumer<Entity> pickup) {

}
