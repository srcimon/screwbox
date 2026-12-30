package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NameGenerator {

    private static final int MAX_RETRIES = 10;
    private final int n;
    //TODO add to documentation
    //TODO other constructors

    private Set<String> dictionary = new HashSet<>();

    public static NameGenerator empty(final int contextLength) {
        return new NameGenerator(contextLength);
    }

    public static NameGenerator spacePreset(final int contextLength) {
        return empty(contextLength)
            .learn(Resources.loadTextLines("assets/names/space.txt"));
    }

    public static NameGenerator britishModernPreset(final int contextLength) {
        return empty(contextLength)
            .learn(Resources.loadTextLines("assets/names/british-modern.txt"));
    }

    public static NameGenerator germanModernFemalePreset(final int contextLength) {
        return empty(contextLength)
            .learn(Resources.loadTextLines("assets/names/german-modern-female.txt"));
    }

    public static NameGenerator germanModernMalePreset(final int contextLength) {
        return empty(contextLength)
            .learn(Resources.loadTextLines("assets/names/german-modern-female.txt"));
    }

    public NameGenerator(int contextLength) {
        //TODO validate
        this.n = contextLength+1;
    }

    public NameGenerator learn(String... words) {
        learn(Arrays.asList(words));
        return this;
    }

    public NameGenerator learn(List<String> words) {
        dictionary.addAll(words);
        return this;
    }


    public String nextName() {
        return nextName(4, 20);
    }

    public String nextName(final int minLength, final int maxLength) {
        //TODO validate
        String name = nextName(n);
        int retries = 0;
        while (dictionary.contains(name) || name.length() < minLength || name.length() > maxLength) {
            name = nextName(n);
            retries++;
            if (retries > MAX_RETRIES) {
                throw new IllegalStateException("failed to create name. Please try add more words to dictionary or use reduced context length.");
            }
        }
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
