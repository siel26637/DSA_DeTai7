package core.heap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.KeywordEntry;

public class TopKSuggestor {
    private static final Comparator<KeywordEntry> BEST_FIRST = (a, b) -> {
        int byFrequency = Long.compare(b.frequency, a.frequency);
        return byFrequency != 0 ? byFrequency : a.word.compareTo(b.word);
    };

    private static final Comparator<KeywordEntry> WORST_FIRST = BEST_FIRST.reversed();
    private final int k;
    private final MinHeap<KeywordEntry> heap = new MinHeap<>(WORST_FIRST);

    public TopKSuggestor(int k) {
        this.k = Math.max(0, k);
    }

    public void offer(String word, long frequency) {
        if (k == 0 || word == null) return;
        KeywordEntry entry = new KeywordEntry(word, frequency);
        if (heap.size() < k) {
            heap.push(entry);
        } else if (BEST_FIRST.compare(entry, heap.peek()) < 0) {
            heap.pop();
            heap.push(entry);
        }
    }

    public List<KeywordEntry> getResult() {
        List<KeywordEntry> result = new ArrayList<>();
        while (!heap.isEmpty()) result.add(heap.pop());
        result.sort(BEST_FIRST);
        for (KeywordEntry entry : result) heap.push(entry);
        return result;
    }
}
