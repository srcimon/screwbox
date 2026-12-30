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

    private static final int MAX_RETRIES = 20;
    public static final String TERMINATOR = "$";

    private final int n;
    private final String initialContext;
    private final Set<String> dictionary = new HashSet<>();
    private final Set<String> createdNames = new HashSet<>();

    /**
     * Returns the dictionary that can be used to generate names. Generator will never generate a name that comes directly from the dictionary.
     */
    public Set<String> dictionary() {
        return dictionary;
    }

    /**
     * Adds a set of space object names to the {@link #dictionary()}.
     */
    public NameGenerator learnSpaceNames() {
        return learn(Resources.loadTextLines("assets/names/space.txt"));
    }

    /**
     * Adds a set of modern british names to the {@link #dictionary()}.
     */
    public NameGenerator learnBritishModernNames() {
        return learn(Resources.loadTextLines("assets/names/british-modern.txt"));
    }

    /**
     * Adds a set of modern german female names to the {@link #dictionary()}.
     */
    public NameGenerator lernGermanModernFemaleNames() {
        return learn(Resources.loadTextLines("assets/names/german-modern-female.txt"));
    }

    /**
     * Adds a set of modern german male names to the {@link #dictionary()}.
     */
    public NameGenerator lernGermanModernMaleNames() {
        return learn(Resources.loadTextLines("assets/names/german-modern-male.txt"));
    }

    private NameGenerator(final int n) {
        this.n = n;
        this.initialContext = "^".repeat(n - 1);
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

    /**
     * Adds the specified words to the {@link #dictionary()}.
     */
    public NameGenerator learn(final String... words) {
        learn(Arrays.asList(words));
        return this;
    }

    /**
     * Adds the specified words to the {@link #dictionary()}.
     */
    public NameGenerator learn(final List<String> words) {
        dictionary.addAll(words);
        return this;
    }


    /**
     * Generates the next name with length between 4 and 12 characters.
     */
    public String nextName() {
        return nextName(4, 12);
    }

    /**
     * Generates the next name within the specified length.
     */
    public String nextName(final int minLength, final int maxLength) {
        Validate.range(minLength, 2, maxLength, "minLength must be between 1 and max length");
        Validate.range(maxLength, minLength, 40, "maxLength must be between min length and 40");
        if (dictionary.isEmpty()) {
            throw new IllegalStateException("could not genrate names because dictionary is empty");
        }
        String name = createName(maxLength);
        int retries = 0;
        while (name == null || dictionary.contains(name) || createdNames.contains(name) || name.length() < minLength || name.length() > maxLength) {
            name = createName(maxLength);
            retries++;
            if (retries > MAX_RETRIES) {
                throw new IllegalStateException("failed to create name. Please try add more words to dictionary or use reduced context length.");
            }
        }
        createdNames.add(name);
        return name;
    }

    private String createName(final int maxLength) {
        var ngrams = splitNgrams();//TODO use Caching
        var contextMap = buildContextMap(ngrams);
        String context = initialContext;
        final StringBuilder name = new StringBuilder();
        boolean first = true;
        while (true) {
            final String value = ListUtil.pickRandom(contextMap.get(context));
            if (value.equals(TERMINATOR)) {
                break;
            }
            name.append(first ? value.toUpperCase() : value);
            context = context.substring(1, n - 1) + value;
            first = false;

            // stop here when already failed to create a name within requested length
            if(name.length() > maxLength) {
               return null;
            }
        }
        return name.toString();
    }

    private Map<String, List<String>> buildContextMap(List<String> ngrams) {
        final var map = new HashMap<String, List<String>>();
        for (final var ngram : ngrams) {
            String context = ngram.substring(0, n - 1);
            var entry = map.getOrDefault(context, new ArrayList<>());
            entry.add(ngram.substring(n - 1, n));
            map.put(context, entry);
        }
        return map;
    }

    private List<String> splitNgrams() {
        final List<String> ngrams = new ArrayList<>();
        for (final var name : dictionary) {
            var fullname = initialContext + name + TERMINATOR;
            int index = 0;
            while (index < fullname.length() - n + 1) {
                ngrams.add(fullname.substring(index, index + n).toLowerCase());
                index++;
            }
        }

        return ngrams;
    }

}
