package model;

import java.util.Objects;

public class KeywordEntry {
    public final String word;
    public final long frequency;

    public KeywordEntry(String word, long frequency) {
        this.word = word;
        this.frequency = frequency;
    }
        public String getWord() {
        return word;
    }

    public long getFrequency() {
        return frequency;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof KeywordEntry)) {
            return false;
        }
        KeywordEntry entry = (KeywordEntry) other;
        return frequency == entry.frequency && word.equals(entry.word);
    }

    @Override
    public int hashCode() {
        return Objects.hash(word, frequency);
    }

    @Override
    public String toString() {
        return word + "\t" + frequency;
    }
}
