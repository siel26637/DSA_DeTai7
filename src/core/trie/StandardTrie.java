package core.trie;

import core.heap.TopKSuggestor;
import model.AutocompleteEngine;
import model.KeywordEntry;
import model.TextNormalizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.ObjLongConsumer;

public class StandardTrie implements AutocompleteEngine {
    private final TrieNode root = new TrieNode();
    private long nodeCount = 1;
    private long wordCount;

    @Override
    public void insert(String word, long frequency) {
        if (frequency < 0) {
            throw new IllegalArgumentException("frequency must not be negative");
        }
        String key = TextNormalizer.normalize(word);
        if (key.isEmpty()) {
            return;
        }
        TrieNode node = root;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            TrieNode child = node.children.get(c);
            if (child == null) {
                child = new TrieNode();
                node.children.put(c, child);
                nodeCount++;
            }
            node = child;
        }
        if (!node.isEnd) {
            node.isEnd = true;
            wordCount++;
        }
        node.frequency = frequency;
    }

    public TrieNode findPrefixNode(String prefix) {
        String key = TextNormalizer.normalize(prefix);
        TrieNode node = root;
        for (int i = 0; i < key.length() && node != null; i++) {
            node = node.children.get(key.charAt(i));
        }
        return node;
    }

    public boolean search(String word) {
        TrieNode node = findPrefixNode(word);
        return node != null && node.isEnd;
    }

    @Override
    public boolean incrementFrequency(String word) {
        TrieNode node = findPrefixNode(word);
        if (node == null || !node.isEnd) {
            return false;
        }
        node.frequency++;
        return true;
    }

    @Override
    public List<KeywordEntry> suggest(String prefix, int k) {
        if (k <= 0) {
            return new ArrayList<>();
        }
        String key = TextNormalizer.normalize(prefix);
        TrieNode start = findPrefixNode(key);
        if (start == null) {
            return new ArrayList<>();
        }
        TopKSuggestor suggestor = new TopKSuggestor(k);
        traverse(start, new StringBuilder(key), suggestor::offer);
        return suggestor.getResult();
    }

    @Override
    public List<KeywordEntry> getAllEntries() {
        List<KeywordEntry> entries = new ArrayList<>();
        traverse(root, new StringBuilder(), (word, frequency) -> entries.add(new KeywordEntry(word, frequency)));
        return entries;
    }

    private void traverse(TrieNode node, StringBuilder path, ObjLongConsumer<String> visitor) {
        if (node.isEnd) {
            visitor.accept(path.toString(), node.frequency);
        }
        for (Map.Entry<Character, TrieNode> child : node.children.entrySet()) {
            path.append(child.getKey().charValue());
            traverse(child.getValue(), path, visitor);
            path.setLength(path.length() - 1);
        }
    }

    @Override
    public long getNodeCount() {
        return nodeCount;
    }

    @Override
    public long getWordCount() {
        return wordCount;
    }

    public int getHeight() {
        return height(root);
    }

    private int height(TrieNode node) {
        int max = 0;
        for (TrieNode child : node.children.values()) {
            max = Math.max(max, 1 + height(child));
        }
        return max;
    }
}
