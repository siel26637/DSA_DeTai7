package model;

import java.util.List;

public interface AutocompleteEngine {
    void insert(String word, long frequency);

    List<KeywordEntry> suggest(String prefix, int k);

    boolean incrementFrequency(String word);

    long getNodeCount();

    long getWordCount();

    List<KeywordEntry> getAllEntries();
}
