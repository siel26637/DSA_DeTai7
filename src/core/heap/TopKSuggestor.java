package core.heap;

import model.KeywordEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TopKSuggestor {
    private final int k;
    private final List<KeywordEntry> candidates = new ArrayList<>();

    public TopKSuggestor(int k) {
        this.k = k;
    }

    public void offer(String word, long frequency) {
        candidates.add(new KeywordEntry(word, frequency));
    }

    public List<KeywordEntry> getResult() {
        Comparator<KeywordEntry> order = (a, b) -> {
            int byFrequency = Long.compare(b.frequency, a.frequency);
            return byFrequency != 0 ? byFrequency : a.word.compareTo(b.word);
        };
        candidates.sort(order);
        return new ArrayList<>(candidates.subList(0, Math.max(0, Math.min(k, candidates.size()))));
    }
}
