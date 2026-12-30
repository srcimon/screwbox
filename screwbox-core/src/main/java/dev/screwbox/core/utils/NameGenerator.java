package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NameGenerator {

    private final List<String> knowledgeBase = new ArrayList<>();

    //TODO other constructors
    public static NameGenerator scify() {
        return new NameGenerator(List.of("Voidix", "Xan", "Cygnus", "Pulsar", "Agnox", "Lasor"));
    }

    private NameGenerator(final List<String> names) {
        train(names);
    }

    public void train(String... names) {
        train(List.of(names));
    }

    public void train(List<String> names) {
        //TODO validate length of names?
        knowledgeBase.addAll(names);
    }

    public String generateN2() {
        return generateN(2);
    }

    public String generateN3() {
        return generateN(3);
    }

    public String generateN4() {
        return generateN(4);
    }

    private String generateN(final int n) {"Herny", "Tom", "Valentina", "Julia", "Tabea", "Heinz", "Heinrich", "Ulich", "Elsa", "Ekrem", "Maximilian", "Max", "Debora", "Sebastian", "Elisa", "Ralf"
        var ngrams = splitNgrams(n);//TODO use Caching
        System.out.println("-----");
        var contextMap = buildContextMap(ngrams, n);
        String context = "^".repeat(n-1);
        StringBuilder name = new StringBuilder();
        boolean first = true;
        while(true) {
            System.out.println("context: " + context);
            String value = ListUtil.pickRandom(contextMap.get(context));
            System.out.println("value: " + value);
            if(value.equals("$")) {
                break;
            }
            name.append(first ? value.toUpperCase() : value);
            context =  context.substring (1, n-1) + value;
            first=false;
        }
        return name.toString();
    }

    private Map<String, List<String>> buildContextMap(List<String> ngrams, final int n) {
        final var map = new HashMap<String, List<String>>();
        for(final var ngram : ngrams) {
            String context = ngram.substring(0, n - 1);
            var entry = map.getOrDefault(context, new ArrayList<>());
            entry.add(ngram.substring(n-1,n));
            map.put(context, entry);
        }
        return map;
    }

    @Deprecated
    public static void main(String[] args) {
        var gen = new NameGenerator(List.of());
        System.out.println(gen.generateN3());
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

        ngrams.forEach(System.out::println);
        return ngrams;
    }

}
