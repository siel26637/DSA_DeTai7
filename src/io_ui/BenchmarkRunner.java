package io_ui;

import core.trie.CompressedTrie;
import core.trie.StandardTrie;
import model.AutocompleteEngine;
import model.KeywordEntry;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Supplier;

public class BenchmarkRunner {

    private static final String DATA_FILE = "data/keywords_100k.txt";
    private static final String CSV_OUTPUT = "data/benchmark_results.csv";
    private static final int[] PREFIX_LENGTHS = {0, 1, 2, 3, 5, 8, 12};
    private static final int TOP_K = 10;
    private static final int QUERIES_PER_LENGTH = 300;
    private static final int WARMUP_RUNS = 200;

    static class LoadMetrics {
        String name;
        long wordCount;
        long nodeCount;
        double loadTimeMs;
        double usedMemoryMB;
        AutocompleteEngine engine;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== BAT DAU BENCHMARK: STANDARD TRIE vs COMPRESSED TRIE ===");
        System.out.println("Du lieu: " + DATA_FILE + " | Top-K: " + TOP_K + "\n");

        LoadMetrics stdMetrics = measureLoadAndMemory("StandardTrie", StandardTrie::new);
        LoadMetrics compMetrics = measureLoadAndMemory("CompressedTrie", CompressedTrie::new);

        printMemoryComparison(stdMetrics, compMetrics);

        List<String> allWords = extractWords(stdMetrics.engine);
        Map<Integer, List<String>> querySets = buildQuerySets(allWords);

        verifyConsistency(stdMetrics.engine, compMetrics.engine, querySets);

        System.out.println("\n--- THOI GIAN PHAN HOI THEO DO DAI TIEN TO (don vi: microsecond - us) ---");
        System.out.printf("%-10s | %-15s | %-15s | %-15s | %-15s%n",
                "PrefixLen", "Std Avg (us)", "Std P95 (us)", "Comp Avg (us)", "Comp P95 (us)");
        System.out.println("--------------------------------------------------------------------------------");

        try (BufferedWriter csv = Files.newBufferedWriter(Paths.get(CSV_OUTPUT), StandardCharsets.UTF_8)) {
            csv.write("SECTION,ENGINE,WORDS,NODES,MEMORY_MB,LOAD_TIME_MS\n");
            csv.write(String.format(Locale.ROOT, "MEMORY,%s,%d,%d,%.2f,%.2f%n",
                    stdMetrics.name, stdMetrics.wordCount, stdMetrics.nodeCount,
                    stdMetrics.usedMemoryMB, stdMetrics.loadTimeMs));
            csv.write(String.format(Locale.ROOT, "MEMORY,%s,%d,%d,%.2f,%.2f%n",
                    compMetrics.name, compMetrics.wordCount, compMetrics.nodeCount,
                    compMetrics.usedMemoryMB, compMetrics.loadTimeMs));
            csv.write("\n");

            csv.write("PREFIX_LEN,STD_AVG_US,STD_P95_US,COMP_AVG_US,COMP_P95_US\n");

            for (int len : PREFIX_LENGTHS) {
                List<String> queries = querySets.get(len);
                double[] stdStats = measureLatency(stdMetrics.engine, queries);
                double[] compStats = measureLatency(compMetrics.engine, queries);

                System.out.printf("%-10d | %-15.2f | %-15.2f | %-15.2f | %-15.2f%n",
                        len, stdStats[0], stdStats[1], compStats[0], compStats[1]);

                csv.write(String.format(Locale.ROOT, "%d,%.2f,%.2f,%.2f,%.2f%n",
                        len, stdStats[0], stdStats[1], compStats[0], compStats[1]));
            }
        }

        System.out.println("\nDa xuat bang so lieu ra file: " + CSV_OUTPUT);
    }

    private static LoadMetrics measureLoadAndMemory(String name, Supplier<AutocompleteEngine> factory)
            throws IOException, InterruptedException {
        forceGC();
        long memBefore = getUsedMemoryBytes();

        AutocompleteEngine engine = factory.get();
        long t0 = System.nanoTime();
        DataLoader.load(DATA_FILE, engine);
        long t1 = System.nanoTime();

        forceGC();
        long memAfter = getUsedMemoryBytes();

        LoadMetrics m = new LoadMetrics();
        m.name = name;
        m.engine = engine;
        m.wordCount = engine.getWordCount();
        m.nodeCount = engine.getNodeCount();
        m.loadTimeMs = (t1 - t0) / 1_000_000.0;
        m.usedMemoryMB = Math.max(0, memAfter - memBefore) / (1024.0 * 1024.0);
        return m;
    }

    private static void printMemoryComparison(LoadMetrics std, LoadMetrics comp) {
        double nodeReduction = (1.0 - (double) comp.nodeCount / std.nodeCount) * 100.0;
        double memReduction = (std.usedMemoryMB > 0)
                ? (1.0 - comp.usedMemoryMB / std.usedMemoryMB) * 100.0 : 0.0;

        System.out.println("--- SO SANH BO NHO & SO NUT ---");
        System.out.printf("%-16s | %-10s | %-12s | %-12s | %-12s%n",
                "Engine", "So tu", "So nut", "RAM (MB)", "Nap (ms)");
        System.out.println("-----------------------------------------------------------------------");
        System.out.printf("%-16s | %,10d | %,12d | %12.2f | %12.2f%n",
                std.name, std.wordCount, std.nodeCount, std.usedMemoryMB, std.loadTimeMs);
        System.out.printf("%-16s | %,10d | %,12d | %12.2f | %12.2f%n",
                comp.name, comp.wordCount, comp.nodeCount, comp.usedMemoryMB, comp.loadTimeMs);
        System.out.printf("=> Ket qua nen: Giam %.2f%% so nut | Tiet kiem %.2f%% RAM%n",
                nodeReduction, memReduction);
    }

    private static List<String> extractWords(AutocompleteEngine engine) {
        List<KeywordEntry> entries = engine.getAllEntries();
        List<String> words = new ArrayList<>(entries.size());
        for (KeywordEntry e : entries) {
            words.add(e.getWord());
        }
        return words;
    }

    private static Map<Integer, List<String>> buildQuerySets(List<String> allWords) {
        Random rnd = new Random(2026);
        Map<Integer, List<String>> map = new LinkedHashMap<>();

        for (int len : PREFIX_LENGTHS) {
            List<String> queries = new ArrayList<>(QUERIES_PER_LENGTH);
            if (len == 0) {
                for (int i = 0; i < QUERIES_PER_LENGTH; i++) {
                    queries.add("");
                }
            } else {
                int attempts = 0;
                while (queries.size() < QUERIES_PER_LENGTH && attempts < QUERIES_PER_LENGTH * 10) {
                    attempts++;
                    String w = allWords.get(rnd.nextInt(allWords.size()));
                    if (w.length() >= len) {
                        queries.add(w.substring(0, len));
                    }
                }
            }
            map.put(len, queries);
        }
        return map;
    }

    private static void verifyConsistency(AutocompleteEngine std, AutocompleteEngine comp,
                                          Map<Integer, List<String>> querySets) {
        int mismatches = 0;
        for (List<String> queries : querySets.values()) {
            for (int i = 0; i < Math.min(30, queries.size()); i++) {
                String q = queries.get(i);
                List<KeywordEntry> r1 = std.suggest(q, TOP_K);
                List<KeywordEntry> r2 = comp.suggest(q, TOP_K);
                if (!sameResults(r1, r2)) {
                    mismatches++;
                    if (mismatches <= 3) {
                        System.err.println("[CANH BAO] Lech ket qua tai tien to: \"" + q + "\"");
                    }
                }
            }
        }
        if (mismatches == 0) {
            System.out.println("\n[KIEM CHUNG] Ket qua Top-K cua StandardTrie va CompressedTrie KHOP 100%.");
        } else {
            System.err.println("\n[KIEM CHUNG] Phat hien " + mismatches + " truy van bi lech ket qua!");
        }
    }

    private static boolean sameResults(List<KeywordEntry> a, List<KeywordEntry> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i).getWord().equals(b.get(i).getWord())
                    || a.get(i).getFrequency() != b.get(i).getFrequency()) {
                return false;
            }
        }
        return true;
    }
    private static double[] measureLatency(AutocompleteEngine engine, List<String> queries) {
        // Warm-up JVM JIT compiler
        for (int i = 0; i < WARMUP_RUNS; i++) {
            engine.suggest(queries.get(i % queries.size()), TOP_K);
        }

        double[] timesUs = new double[queries.size()];
        double sum = 0;
        for (int i = 0; i < queries.size(); i++) {
            String q = queries.get(i);
            long t0 = System.nanoTime();
            engine.suggest(q, TOP_K);
            long t1 = System.nanoTime();
            timesUs[i] = (t1 - t0) / 1_000.0;
            sum += timesUs[i];
        }

        Arrays.sort(timesUs);
        double avg = sum / queries.size();
        double p95 = timesUs[(int) Math.floor(0.95 * (timesUs.length - 1))];
        return new double[]{avg, p95};
    }

    private static void forceGC() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            System.gc();
            Thread.sleep(100);
        }
    }

    private static long getUsedMemoryBytes() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}
