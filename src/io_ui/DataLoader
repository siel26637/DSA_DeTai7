package io_ui;

import model.AutocompleteEngine;
import model.KeywordEntry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    private static final int BUFFER_SIZE = 64 * 1024; // 64KB buffer cho tốc độ I/O cao

    public static int load(String filePath, AutocompleteEngine engine) throws IOException {
        Path path = Paths.get(filePath);
        int loadedCount = 0;
        int skippedCount = 0;

        try (BufferedReader reader = new BufferedReader(
                Files.newBufferedReader(path, StandardCharsets.UTF_8), BUFFER_SIZE)) {

            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
                        line = line.substring(1);
                    }
                }

                if (line.isBlank()) {
                    continue;
                }

                int tabIdx = line.lastIndexOf('\t');
                if (tabIdx <= 0 || tabIdx == line.length() - 1) {
                    skippedCount++;
                    continue;
                }

                String word = line.substring(0, tabIdx);
                String freqStr = line.substring(tabIdx + 1).trim();

                try {
                    long freq = Long.parseLong(freqStr);
                    if (freq < 0) {
                        skippedCount++;
                        continue;
                    }
                    engine.insert(word, freq);
                    loadedCount++;
                } catch (IllegalArgumentException e) {
                    skippedCount++;
                }
            }
        }

        if (skippedCount > 0) {
            System.out.println("[DataLoader] Bo qua " + skippedCount + " dong khong hop le.");
        }
        return loadedCount;
    }
    public static void save(String filePath, AutocompleteEngine engine) throws IOException {
        Path path = Paths.get(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        List<KeywordEntry> entries = new ArrayList<>(engine.getAllEntries());

        entries.sort((a, b) -> {
            int cmp = Long.compare(b.getFrequency(), a.getFrequency());
            if (cmp != 0) return cmp;
            return a.getWord().compareTo(b.getWord());
        });

        try (BufferedWriter writer = new BufferedWriter(
                Files.newBufferedWriter(path, StandardCharsets.UTF_8), BUFFER_SIZE)) {
            for (KeywordEntry entry : entries) {
                writer.write(entry.getWord());
                writer.write('\t');
                writer.write(Long.toString(entry.getFrequency()));
                writer.newLine();
            }
        }
    }
}
