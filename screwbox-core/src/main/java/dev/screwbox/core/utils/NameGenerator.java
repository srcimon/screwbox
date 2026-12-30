package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generates plausible names based on a set of example names.
 *
 * @since 3.44.0
 */
public final class NameGenerator {

    private static final int MAX_RETRIES = 10;
    private final int n;
    //TODO other constructors

    private Set<String> dictionary = new HashSet<>();
    private Set<String> createdNames = new HashSet<>();

    public Set<String> dictionary() {
        return dictionary;
    }
    public NameGenerator learnSpaceNames() {
        return learn(Resources.loadTextLines("assets/names/space.txt"));
    }

    public NameGenerator learnBritishModernNames() {
        return learn(Resources.loadTextLines("assets/names/british-modern.txt"));
    }

    public NameGenerator lernGermanModernFemaleNames() {
        return learn(Resources.loadTextLines("assets/names/german-modern-female.txt"));
    }

    public NameGenerator lernGermanModernMaleNames() {
        return learn(Resources.loadTextLines("assets/names/german-modern-male.txt"));
    }

    private NameGenerator(int n) {
        this.n = n;
    }

    /**
     * Will use one character for context size of the n-grams. Results will be less plausible but more creative.
     */
    public static NameGenerator creativityHigh() {
        return new NameGenerator(2);
    }

    /**
     * Will use two characters for context size of the n-grams. Results will range between
     * {@link #creativityHigh() high} and {@link #creativityLow() low } creativity.
     */
    public static NameGenerator creativityMedium() {
        return new NameGenerator(3);
    }

    /**
     * Will use three characters for context size of the n-grams. Results will be mostly plausible but not very creative.
     */
    public static NameGenerator creativityLow() {
        return new NameGenerator(4);
    }

    public NameGenerator learn(final String... words) {
        learn(Arrays.asList(words));
        return this;
    }

    public NameGenerator learn(final List<String> words) {
        dictionary.addAll(words);
        return this;
    }


    public String nextName() {
        return nextName(4, 12);
    }

    public String nextName(final int minLength, final int maxLength) {
        //TODO validate
        String name = nextName(n);
        int retries = 0;
        while (dictionary.contains(name) || createdNames.contains(name) || name.length() < minLength || name.length() > maxLength) {
            name = nextName(n);
            retries++;
            if (retries > MAX_RETRIES) {
                throw new IllegalStateException("failed to create name. Please try add more words to dictionary or use reduced context length.");
            }
        }
        createdNames.add(name);
        return name;
    }

    private String nextName(final int n) {
        var ngrams = splitNgrams(n);//TODO use Caching
        var contextMap = buildContextMap(ngrams, n);
        String context = "^".repeat(n - 1);
        StringBuilder name = new StringBuilder();
        boolean first = true;
        while (true) {
            String value = ListUtil.pickRandom(contextMap.get(context));
            if (value.equals("$")) {
                break;
            }
            name.append(first ? value.toUpperCase() : value);
            context = context.substring(1, n - 1) + value;
            first = false;
        }
        return name.toString();
    }

    private Map<String, List<String>> buildContextMap(List<String> ngrams, final int n) {
        final var map = new HashMap<String, List<String>>();
        for (final var ngram : ngrams) {
            String context = ngram.substring(0, n - 1);
            var entry = map.getOrDefault(context, new ArrayList<>());
            entry.add(ngram.substring(n - 1, n));
            map.put(context, entry);
        }
        return map;
    }

    private List<String> splitNgrams(final int n) {
        final List<String> ngrams = new ArrayList<>();

        for (final var name : dictionary) {
            var fullname = "^".repeat(n - 1) + name + "$";
            int index = 0;
            while (index < fullname.length() - n + 1) {
                ngrams.add(fullname.substring(index, index + n).toLowerCase());
                index++;
            }
        }

        return ngrams;
    }

}
