package io_ui;

import core.trie.CompressedTrie;
import core.trie.StandardTrie;
import model.AutocompleteEngine;
import model.KeywordEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class AppDemo {

    private static final String DEFAULT_DATA_FILE = "data/keywords_100k.txt";
    private static final int DEFAULT_TOP_K = 10;

    public static void main(String[] args) {
        String dataFile = (args.length > 0) ? args[0] : DEFAULT_DATA_FILE;
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("==========================================");
        System.out.println("   HE THONG GOI Y TU KHOA (AUTOCOMPLETE)  ");
        System.out.println("==========================================");
        System.out.println("Chon cau truc du lieu:");
        System.out.println("  1. StandardTrie (Trie chuan)");
        System.out.println("  2. CompressedTrie (Radix Tree / Trie nen)");
        System.out.print("Lua chon cua ban [1/2]: ");

        String choice = scanner.nextLine().trim();
        AutocompleteEngine engine = "2".equals(choice) ? new CompressedTrie() : new StandardTrie();
        String engineName = "2".equals(choice) ? "CompressedTrie" : "StandardTrie";

        System.out.println("\nDang nap du lieu tu: " + dataFile + " ...");
        long t0 = System.nanoTime();
        try {
            int lines = DataLoader.load(dataFile, engine);
            double elapsedMs = (System.nanoTime() - t0) / 1_000_000.0;
            System.out.printf("Nap thanh cong %d dong vao %s trong %.2f ms.%n", lines, engineName, elapsedMs);
            System.out.printf("Thong ke: %,d tu | %,d nut%n", engine.getWordCount(), engine.getNodeCount());
        } catch (IOException e) {
            System.err.println("Loi doc file du lieu: " + e.getMessage());
            return;
        }

        int topK = DEFAULT_TOP_K;
        List<KeywordEntry> lastSuggestions = Collections.emptyList();

        System.out.println("\nHuong dan lenh:");
        System.out.println("  - Nhap tien to bat ky (hoac nhan Enter de xem Top-k toan tu dien)");
        System.out.println("  - Nhap #<so> (vd: #1) de chon tu goi y va tang tan suat +1");
        System.out.println("  - Nhap :k <so> de doi so luong goi y Top-k (hien tai: " + topK + ")");
        System.out.println("  - Nhap :exit de luu tan suat moi va thoat\n");

        while (true) {
            System.out.print("Tim kiem > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine();
            String trimmed = input.trim();

            if (trimmed.equalsIgnoreCase(":exit")) {
                break;
            }

            if (trimmed.startsWith(":k ")) {
                try {
                    int newK = Integer.parseInt(trimmed.substring(3).trim());
                    topK = newK;
                    System.out.println("Da doi Top-k thanh: " + topK);
                } catch (NumberFormatException e) {
                    System.out.println("Cu phap khong hop le. Vi du: :k 5");
                }
                continue;
            }

            if (trimmed.startsWith("#") && trimmed.length() > 1) {
                try {
                    int idx = Integer.parseInt(trimmed.substring(1).trim()) - 1;
                    if (idx >= 0 && idx < lastSuggestions.size()) {
                        String chosenWord = lastSuggestions.get(idx).getWord();
                        boolean ok = engine.incrementFrequency(chosenWord);
                        if (ok) {
                            System.out.println("-> Da chon \"" + chosenWord + "\" (tan suat +1).");
                        } else {
                            System.out.println("-> Khong tim thay tu trong tu dien.");
                        }
                    } else {
                        System.out.println("So thu tu khong nam trong danh sach goi y hien tai.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Vui long nhap dung dinh dang #<so>, vi du #1.");
                }
                continue;
            }

            long startSuggest = System.nanoTime();
            lastSuggestions = engine.suggest(input, topK);
            double suggestUs = (System.nanoTime() - startSuggest) / 1_000.0;

            if (lastSuggestions.isEmpty()) {
                System.out.printf("Khong co goi y phu hop (%.2f us).%n", suggestUs);
            } else {
                System.out.printf("Top %d goi y (%.2f us):%n", lastSuggestions.size(), suggestUs);
                for (int i = 0; i < lastSuggestions.size(); i++) {
                    KeywordEntry entry = lastSuggestions.get(i);
                    System.out.printf("  %2d. %-45s (freq: %,d)%n",
                            i + 1, entry.getWord(), entry.getFrequency());
                }
            }
        }

        System.out.println("\nDang luu du lieu cap nhat ra file: " + dataFile + " ...");
        try {
            DataLoader.save(dataFile, engine);
            System.out.println("Da luu thanh cong. Tam biet!");
        } catch (IOException e) {
            System.err.println("Loi khi luu file: " + e.getMessage());
        }
    }
}
