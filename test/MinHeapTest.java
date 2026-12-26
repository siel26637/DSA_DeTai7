import core.heap.MinHeap;
import core.heap.TopKSuggestor;
import model.KeywordEntry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class MinHeapTest {
    public static void main(String[] args) {
        testHeapAgainstPriorityQueue();
        testTopK();
        testEmptyHeap();
        System.out.println("ALL TESTS PASSED");
    }

    private static void testHeapAgainstPriorityQueue() {
        Comparator<Integer> comparator = Integer::compare;
        MinHeap<Integer> actual = new MinHeap<>(comparator);
        PriorityQueue<Integer> expected = new PriorityQueue<>(comparator);
        Random random = new Random(20261226L);
        for (int i = 0; i < 100000; i++) {
            if (expected.isEmpty() || random.nextBoolean()) {
                int value = random.nextInt(2000001) - 1000000;
                actual.push(value);
                expected.offer(value);
            } else {
                assert actual.pop().equals(expected.poll());
            }
            assert actual.size() == expected.size();
            if (!expected.isEmpty()) assert actual.peek().equals(expected.peek());
        }
        while (!expected.isEmpty()) assert actual.pop().equals(expected.poll());
        assert actual.isEmpty();
        System.out.println("MinHeap stress test: 100000 operations passed");
    }

    private static void testTopK() {
        TopKSuggestor suggestor = new TopKSuggestor(3);
        suggestor.offer("xin chao", 10);
        suggestor.offer("apple", 10);
        suggestor.offer("banana", 8);
        suggestor.offer("abc", 10);
        suggestor.offer("zoo", 100);
        List<KeywordEntry> result = suggestor.getResult();
        assert result.size() == 3;
        assert result.get(0).word.equals("zoo");
        assert result.get(1).word.equals("abc");
        assert result.get(2).word.equals("apple");
        assert new TopKSuggestor(0).getResult().isEmpty();
        assert suggestor.getResult().size() == 3;
        System.out.println("TopKSuggestor test passed");
    }

    private static void testEmptyHeap() {
        MinHeap<Integer> heap = new MinHeap<>(Integer::compare);
        assert heap.isEmpty();
        assert heap.size() == 0;
        boolean peekThrown = false;
        try { heap.peek(); } catch (java.util.NoSuchElementException e) { peekThrown = true; }
        assert peekThrown;
        boolean popThrown = false;
        try { heap.pop(); } catch (java.util.NoSuchElementException e) { popThrown = true; }
        assert popThrown;
    }
}
