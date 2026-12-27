package io_ui;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class DatasetGenerator {

    private static final int TARGET_FULL_SIZE = 100_000;
    private static final int TARGET_SAMPLE_SIZE = 1_000;
    private static final double ZIPF_C = 500_000.0;
    private static final double ZIPF_S = 1.05;

    public static void main(String[] args) throws IOException {
        Path dataDir = Paths.get("data");
        Files.createDirectories(dataDir);

        List<String> keywords = generateVietnameseKeywords(TARGET_FULL_SIZE);
        writeZipfDataset(dataDir.resolve("keywords_100k.txt"), keywords);
        writeZipfDataset(dataDir.resolve("keywords_1k.txt"), keywords.subList(0, TARGET_SAMPLE_SIZE));

        System.out.println("Da tao thanh cong:");
        System.out.println("- data/keywords_100k.txt (" + keywords.size() + " tu khoa)");
        System.out.println("- data/keywords_1k.txt (" + TARGET_SAMPLE_SIZE + " tu khoa)");
    }

    private static List<String> generateVietnameseKeywords(int targetCount) {
    
        Set<String> uniqueWords = new LinkedHashSet<>(targetCount * 2);

        String[] intents = {
            "cach lam", "huong dan", "gia", "mua", "review", "top", "hoc", "tai",
            "dia chi", "lich", "tin tuc", "so sanh", "khuyen mai", "sua chua",
            "danh gia", "bao gia", "tim hieu", "bai tap", "de thi", "kinh nghiem",
            "thu thuat", "khoa hoc", "dich vu", "dat ve", "tra cuu"
        };

        String[] topics = {
            "java", "python", "cau truc du lieu", "giai thuat", "lap trinh web",
            "spring boot", "react", "sql", "tieng anh", "ielts", "toeic",
            "iphone 16", "samsung s25", "macbook air", "laptop gaming", "ban phim co",
            "tai nghe bluetooth", "man hinh 4k", "card do hoa", "o cung ssd",
            "pho bo", "bun bo hue", "banh mi", "com tam", "tra sua", "ca phe trung",
            "lau thai", "ga ran", "banh xeo", "che buoi", "nem nuong", "goi cuon",
            "du lich da lat", "ve may bay", "khach san", "homestay", "xe may dien",
            "o to dien", "chung khoan", "gia vang", "ty gia usd", "thoi tiet",
            "bong da", "cau long", "gym", "yoga", "chay bo", "sach hay",
            "phim chieu rap", "nhac tre", "thiet ke do hoa", "photoshop", "excel",
            "powerpoint", "canva", "chatgpt", "tri tue nhan tao", "may giat",
            "tu lanh", "dieu hoa", "noi chien khong dau", "may loc khong khi", "dong ho thong minh"
        };

        String[] modifiers = {
            "ha noi", "tphcm", "da nang", "can tho", "hai phong", "nha trang", "vung tau",
            "2024", "2025", "2026", "moi nhat", "mien phi", "online", "tai nha",
            "co ban", "nang cao", "cho nguoi moi", "chinh hang", "gia re", "chat luong",
            "uy tin", "gan day", "nhanh nhat", "don gian", "chi tiet", "tu a den z",
            "ngon nhat", "tot nhat", "khong can von", "hieu qua", "tiet kiem", "cao cap",
            "cu", "moi", "ban chay", "khuyen dung", "so 1", "chuan", "ngan gon", "day du",
            "ban full", "khong quang cao", "cho sinh vien", "cho tre em", "cho nguoi di lam",
            "buoi sang", "buoi toi", "cuoi tuan", "mua he", "mua dong", "ngay tet",
            "truc tuyen", "offline", "tren dien thoai", "tren may tinh", "windows", "macos",
            "android", "ios", "viet nam", "quoc te", "nhat ban", "han quoc", "chau au",
            "sai gon", "binh thanh", "thu duc", "cau giay", "hoan kiem", "tan binh"
        };

        for (String topic : topics) {
            uniqueWords.add(normalizeBasic(topic));
        }

        for (String intent : intents) {
            for (String topic : topics) {
                uniqueWords.add(normalizeBasic(intent + " " + topic));
            }
        }

        List<String> longTail = new ArrayList<>();
        for (String intent : intents) {
            for (String topic : topics) {
                for (String mod : modifiers) {
                    longTail.add(normalizeBasic(intent + " " + topic + " " + mod));
                }
            }
        }
        Collections.shuffle(longTail, new Random(42));

        for (String phrase : longTail) {
            if (uniqueWords.size() >= targetCount) {
                break;
            }
            uniqueWords.add(phrase);
        }

        return new ArrayList<>(uniqueWords).subList(0, targetCount);
    }

    private static String normalizeBasic(String s) {
        return s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static void writeZipfDataset(Path filePath, List<String> keywords) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (int i = 0; i < keywords.size(); i++) {
                int rank = i + 1;
                long freq = Math.max(1L, Math.round(ZIPF_C / Math.pow(rank, ZIPF_S)));
                writer.write(keywords.get(i));
                writer.write('\t');
                writer.write(Long.toString(freq));
                writer.newLine();
            }
        }
    }
}
