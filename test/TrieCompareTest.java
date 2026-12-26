import core.trie.CompressedTrie;
import core.trie.StandardTrie;
import model.AutocompleteEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TrieCompareTest {
    private static final Random RANDOM = new Random(7);
    private static int passed;


    public static void main(String[] args) {
        StandardTrie standard = new StandardTrie();
        CompressedTrie compressed = new CompressedTrie();

        List<String> words = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            String word = randomText(1 + RANDOM.nextInt(12));
            long frequency = RANDOM.nextInt(50); 
            standard.insert(word, frequency);
            compressed.insert(word, frequency);
            words.add(word);
        }
        check("word count", standard.getWordCount() == compressed.getWordCount());
        check("node count", compressed.getNodeCount() < standard.getNodeCount());

        compare("empty prefix", standard, compressed, "", 10);
        compare("normalize", standard, compressed, "  AB ", 10);
        compare("no match", standard, compressed, "xyz", 10);
        compare("k = 0", standard, compressed, "a", 0);

        for (int i = 0; i < 1000; i++) {
            compare("random prefix", standard, compressed,
                    randomText(1 + RANDOM.nextInt(6)), 1 + RANDOM.nextInt(10));
        }

        for (int i = 0; i < 1000; i++) {
            String word = i % 2 == 0 ? words.get(RANDOM.nextInt(words.size()))
                    : randomText(1 + RANDOM.nextInt(8));
            check("increment " + word,
                    standard.incrementFrequency(word) == compressed.incrementFrequency(word));
            compare("after increment", standard, compressed,
                    word.substring(0, 1), 5);
        }

        check("all entries", standard.getAllEntries().size() == compressed.getAllEntries().size()
                && standard.suggest("", words.size()).equals(compressed.suggest("", words.size())));

        System.out.println("PASSED " + passed + " checks");
        System.out.println("Standard Trie nodes: " + standard.getNodeCount());
        System.out.println("Compressed Trie nodes: " + compressed.getNodeCount());
    }

    
    private static String randomText(int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append("abcd ".charAt(RANDOM.nextInt(5)));
        }
        return text.toString();
    }

    private static void compare(String name, AutocompleteEngine a, AutocompleteEngine b,
                                String prefix, int k) {
        check(name + " [" + prefix + "] k=" + k, a.suggest(prefix, k).equals(b.suggest(prefix, k)));
    }

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
    }
}
