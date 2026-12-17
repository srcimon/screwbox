package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public class ListUtil {

    private static final Random RANDOM = new Random();

    private ListUtil() {
    }

    /**
     * Returns a new list containing all items from both input lists. Doesn't change the input lists.
     */
    public static <T> List<T> combine(final List<T> list, final List<T> other) {
        if (list.isEmpty()) {
            return other;
        }
        if (other.isEmpty()) {
            return list;
        }
        final List<T> all = new ArrayList<>(list);
        all.addAll(other);
        return all;
    }

    /**
     * Returns a new list containing all items from input list and the specified item.
     * Doesn't change the input list.
     *
     * @since 3.8.0
     */
    public static <T> List<T> combine(final List<T> list, final T item) {
        if (list.isEmpty()) {
            return List.of(item);
        }
        final List<T> all = new ArrayList<>(list);
        all.add(item);
        return all;
    }

    /**
     * Returns a new list containing all items from the specified input lists and ensures that only unique items
     * are returned.
     */
    public static <T> List<T> merge(final List<T> list, final List<T> other) {
        if (list.isEmpty()) {
            return other;
        }
        if (other.isEmpty()) {
            return list;
        }
        final Set<T> all = new HashSet<>(list);
        all.addAll(other);
        return new ArrayList<>(all);
    }

    /**
     * Returns a random item from the specified items.
     */
    @SafeVarargs
    public static <T> T pickRandom(final T... items) {
        return pickRandom(List.of(items));
    }

    /**
     * Returns a random item from the specified list.
     */
    public static <T> T pickRandom(final List<T> list) {
        Validate.isFalse(list.isEmpty(), "list must not be empty");
        final var index = RANDOM.nextInt(0, list.size());
        return list.get(index);
    }

    /**
     * Returns {@code true} if the given {@link List} contains duplicate entries.
     */
    public static <T> boolean containsDuplicates(final List<T> list) {
        final List<T> uniques = new ArrayList<>();

        for (final T value : list) {
            if (!uniques.contains(value)) {
                uniques.add(value);
            }
        }
        return uniques.size() != list.size();
    }

    /**
     * A performant integer array conversion.
     *
     * @since 3.17.0
     */
    public static int[] toIntArray(final List<Integer> integers) {
        final int[] intArray = new int[integers.size()];
        for (int i = 0; i < integers.size(); i++) {
            intArray[i] = integers.get(i);
        }
        return intArray;
    }

    /**
     * Returns an empty list when null or the input list when non null.
     *
     * @since 3.44.0
     */
    public static <T> List<T> emptyWhenNull(final List<T> list) {
        return Objects.isNull(list) ? Collections.emptyList() : list;
    }
}
