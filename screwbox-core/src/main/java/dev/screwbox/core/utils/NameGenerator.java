package dev.screwbox.core.utils;

import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.assets.AssetBundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class NameGenerator {

    //TODO other constructors

    private NameGenerator() {

    }

    public enum Names implements AssetBundle<List<String>> {

        BRITISH_MODERN("assets/names/british-modern.txt");

        private final Asset<List<String>> asset;

        Names(final String file) {
            this.asset = Asset.asset(() -> Resources.loadTextLines(file));
        }

        @Override
        public Asset<List<String>> asset() {
            return asset;
        }
    }

    public record NameOptions(int n, int minLength, int maxLength, int maxTries, List<String> dictionary) {

        public static NameOptions dictionary(Names dictionary) {
            return new NameOptions(dictionary.get());
        }

        private NameOptions(final List<String> dictionary) {
            this(3, 4, 16, 10, dictionary);
        }
    }


    public static String generate(final NameOptions options) {
        String name = generateName(options.dictionary(), options.n());
        while (options.dictionary().contains(name) || name.length() < options.minLength() || name.length() > options.maxLength()) {
            name = generateName(options.dictionary(), options.n());
        }
        return name;
    }

    private static String generateName(List<String> dictionary, final int n) {
        var ngrams = splitNgrams(dictionary, n);//TODO use Caching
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

    private static Map<String, List<String>> buildContextMap(List<String> ngrams, final int n) {
        final var map = new HashMap<String, List<String>>();
        for (final var ngram : ngrams) {
            String context = ngram.substring(0, n - 1);
            var entry = map.getOrDefault(context, new ArrayList<>());
            entry.add(ngram.substring(n - 1, n));
            map.put(context, entry);
        }
        return map;
    }

    //TODO implement NameBundle.BRITISH_MODERN...
    @Deprecated
    public static void main(String[] args) {
        for (int i = 0; i < 10; i++) {
            System.out.println(NameGenerator.generate(NameOptions.dictionary(Names.BRITISH_MODERN)));

        }
    }

    private static List<String> splitNgrams(final List<String> dictionary, final int n) {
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
