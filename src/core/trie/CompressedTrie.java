package core.trie;

import core.heap.TopKSuggestor;
import model.AutocompleteEngine;
import model.KeywordEntry;
import model.TextNormalizer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ObjLongConsumer;

public class CompressedTrie implements AutocompleteEngine {
    private final RadixNode root = new RadixNode("");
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
        RadixNode node = root;
        int i = 0; 
        while (i < key.length()) {
            RadixNode child = node.getChild(key.charAt(i));
            if (child == null) {
                RadixNode leaf = new RadixNode(key.substring(i));
                node.putChild(leaf);
                nodeCount++;
                mark(leaf, frequency);
                return;
            }
            int len = commonLength(child.edgeLabel, key, i);
            if (len < child.edgeLabel.length()) { 
                RadixNode mid = new RadixNode(child.edgeLabel.substring(0, len));
                child.edgeLabel = child.edgeLabel.substring(len);
                mid.putChild(child);
                node.putChild(mid); 
                nodeCount++;
                child = mid;
            }
            node = child;
            i += len;
        }
        mark(node, frequency);
    }

    @Override
    public List<KeywordEntry> suggest(String prefix, int k) {
        if (k <= 0) {
            return new ArrayList<>();
        }
        String key = TextNormalizer.normalize(prefix);
        RadixNode node = root;
        StringBuilder path = new StringBuilder(); 
        int i = 0;
        while (i < key.length()) {
            RadixNode child = node.getChild(key.charAt(i));
            if (child == null) {
                return new ArrayList<>();
            }
            int len = commonLength(child.edgeLabel, key, i);
           
            if (len < child.edgeLabel.length() && i + len < key.length()) {
                return new ArrayList<>();
            }
            node = child; 
            path.append(child.edgeLabel);
            i += len;
        }
        TopKSuggestor suggestor = new TopKSuggestor(k);
        traverse(node, path, suggestor::offer);
        return suggestor.getResult();
    }

    @Override
    public boolean incrementFrequency(String word) {
        RadixNode node = findWord(TextNormalizer.normalize(word));
        if (node == null) {
            return false;
        }
        node.frequency++;
        return true;
    }

    @Override
    public List<KeywordEntry> getAllEntries() {
        List<KeywordEntry> entries = new ArrayList<>();
        traverse(root, new StringBuilder(),
                (word, frequency) -> entries.add(new KeywordEntry(word, frequency)));
        return entries;
    }

    @Override
    public long getNodeCount() {
        return nodeCount;
    }

    @Override
    public long getWordCount() {
        return wordCount;
    }

    
    private RadixNode findWord(String word) {
        RadixNode node = root;
        int i = 0;
        while (i < word.length()) {
            RadixNode child = node.getChild(word.charAt(i));
            if (child == null || !word.startsWith(child.edgeLabel, i)) {
                return null;
            }
            node = child;
            i += child.edgeLabel.length();
        }
        return node.isEnd ? node : null;
    }

    
    private void traverse(RadixNode node, StringBuilder path, ObjLongConsumer<String> visitor) {
        if (node.isEnd) {
            visitor.accept(path.toString(), node.frequency);
        }
        if (node.children == null) {
            return;
        }
        for (RadixNode child : node.children.values()) {
            int oldLength = path.length();
            path.append(child.edgeLabel);
            traverse(child, path, visitor);
            path.setLength(oldLength);
        }
    }

    private int commonLength(String label, String word, int start) {
        int n = 0;
        while (n < label.length() && start + n < word.length()
                && label.charAt(n) == word.charAt(start + n)) {
            n++;
        }
        return n;
    }

    private void mark(RadixNode node, long frequency) {
        if (!node.isEnd) {
            node.isEnd = true;
            wordCount++;
        }
        node.frequency = frequency;
    } 
}
