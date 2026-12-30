package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NameGenerator {

    private final Set<String> knowledgeBase = new HashSet<>();

    //TODO other constructors
    public static NameGenerator britishModern() {
        var nameGenerator = new NameGenerator();
        nameGenerator.trainFromFile("assets/names/british-modern.txt");
        return nameGenerator;
    }

    public static NameGenerator germanModernMale() {
        var nameGenerator = new NameGenerator();
        nameGenerator.trainFromFile("assets/names/german-modern-male.txt");
        return nameGenerator;
    }

    public static NameGenerator germanModernFemale() {
        var nameGenerator = new NameGenerator();
        nameGenerator.trainFromFile("assets/names/german-modern-female.txt");
        return nameGenerator;
    }

    private NameGenerator() {

    }

    public void trainFromFile(String fileName) {
        train(Resources.loadTextLines(fileName));
    }


    public void train(String... names) {
        train(List.of(names));
    }

    public void train(List<String> names) {
        //TODO validate length of names?
        for (final String name : names) {
            knowledgeBase.addAll(Arrays.asList(name.split(" ")));
        }
    }

    public String generate(final NameOptions options) {
        String name = generateName(options.n());
        while (knowledgeBase.contains(name) || name.length() < options.minLength() || name.length() > options.maxLength()) {
            name = generateName(options.n());
        }
        return name;
    }

    private String generateName(int n) {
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

    public record NameOptions(int n, int minLength, int maxLength, int maxTries) {

    }

    @Deprecated
    public static void main(String[] args) {
        var gen = NameGenerator.germanModernMale();
        for (int i = 0; i < 10; i++) {
            System.out.println(gen.generate(new NameOptions(2, 4, 10, 10)));

        }
    }

    private List<String> splitNgrams(final int n) {
        final List<String> ngrams = new ArrayList<>();

        for (final var name : knowledgeBase) {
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
