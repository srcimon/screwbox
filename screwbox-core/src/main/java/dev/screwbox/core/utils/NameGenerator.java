package dev.screwbox.core.utils;

import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.assets.AssetBundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NameGenerator {

    //TODO add to documentation
    //TODO other constructors

    private Set<String> dictionary = new HashSet<>();

    public NameGenerator(NameDictionary dictionary) {
        this.dictionary.addAll(dictionary.get());
    }

    public enum NameDictionary implements AssetBundle<List<String>> {

        BRITISH_MODERN("assets/names/british-modern.txt"),
        SPACE_OBJECTS("assets/names/space-objects.txt"),
        GERMAN_MODERN_FEMALE("assets/names/german-modern-female.txt"),
        GERMAN_MODERN_MALE("assets/names/german-modern-male.txt");

        private final Asset<List<String>> asset;

        NameDictionary(final String file) {
            this.asset = Asset.asset(() -> Resources.loadTextLines(file));
        }

        @Override
        public Asset<List<String>> asset() {
            return asset;
        }
    }

    public String nextName() {
        return nextName(3, 4, 16);
    }

    public String nextName(int n, int minLength, int maxLength) {
        String name = nextName(n);
        while (dictionary.contains(name) || name.length() < minLength || name.length() > maxLength) {
            name = nextName(n);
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
