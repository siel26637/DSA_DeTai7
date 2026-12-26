import core.trie.StandardTrie;
import model.KeywordEntry;

import java.util.List;
import java.util.stream.Collectors;

public class StandardTrieTest {
    private static int passed;

    public static void main(String[] args) {
        StandardTrie trie = new StandardTrie();
        check("empty trie", trie.suggest("", 5).isEmpty() && trie.getNodeCount() == 1 && trie.getHeight() == 0);

        trie.insert("cau", 10);
        trie.insert("cau truc", 30);
        trie.insert("cay", 30);
        trie.insert("ca", 5);
        trie.insert("  CAU  ", 20);

        check("word count", trie.getWordCount() == 4);
        check("node count", trie.getNodeCount() == 10);
        check("height", trie.getHeight() == 8);
        check("empty prefix and tie", words(trie.suggest("", 3)).equals("cau truc,cay,cau"));
        check("fewer than k", words(trie.suggest("cau", 10)).equals("cau truc,cau"));
        check("no match", trie.suggest("xyz", 5).isEmpty());
        check("k <= 0", trie.suggest("ca", 0).isEmpty() && trie.suggest("ca", -1).isEmpty());
        check("normalize", words(trie.suggest("  CaU ", 1)).equals("cau truc"));
        check("special characters", trie.suggest("@#$", 5).isEmpty());
        check("null input", trie.suggest(null, 1).size() == 1 && !trie.incrementFrequency(null));
        check("search", trie.search("ca") && !trie.search("c"));
        check("increment non-word", !trie.incrementFrequency("cau t"));

        for (int i = 0; i < 15; i++) {
            check("increment", trie.incrementFrequency("ca"));
        }
        check("rank changes", trie.suggest("ca", 4).get(2).equals(new KeywordEntry("ca", 20)));
        check("all entries", trie.getAllEntries().size() == 4);

        System.out.println("PASSED " + passed + " checks");
    }

    private static String words(List<KeywordEntry> entries) {
        return entries.stream().map(e -> e.word).collect(Collectors.joining(","));
    }

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
    }
}
