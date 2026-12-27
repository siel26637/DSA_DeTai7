# Đề tài 7: Gợi ý tự hoàn thành từ khóa tìm kiếm

**Môn học:** Cấu trúc dữ liệu và giải thuật

**Tên nhóm:** ...

## Thành viên

| MSSV | Họ và tên | Phần việc |
|---|---|---|
| 25133053 | Lê Chấn Phát | Standard Trie, tích hợp |
| 25133073 | Đoàn Đức Tín | Heap, Top-k |
| 25133083 | Phạm Quốc Việt | Compressed Trie |
| 25133008 | Nguyễn Hoàng Gia Bảo | Dữ liệu, demo, benchmark |

## Cấu trúc

| Thư mục | Nội dung |
|---|---|
| `src/model` | KeywordEntry, AutocompleteEngine, TextNormalizer |
| `src/core/trie` | TrieNode, StandardTrie, RadixNode, CompressedTrie |
| `src/core/heap` | MinHeap, TopKSuggestor |
| `src/io_ui` | DataLoader, AppDemo, BenchmarkRunner |
| `test` | Kiểm thử |
| `data` | Dữ liệu từ khóa |
| `report` | Báo cáo và slide |

## Cách chạy (JDK 11 trở lên)

Chạy các lệnh tại thư mục gốc của dự án.

Biên dịch trên PowerShell:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src,test -Filter *.java).FullName
```

Biên dịch trên Linux, macOS, Git Bash:

```bash
javac -encoding UTF-8 -d out $(find src test -name "*.java")
```

Chương trình demo và đo hiệu năng:

```bash
java -cp out io_ui.AppDemo
java -cp out io_ui.BenchmarkRunner
```

Kiểm thử:

```bash
java -cp out StandardTrieTest
java -cp out TrieCompareTest
java -cp out MinHeapTest
```

## Quy ước

- Dữ liệu: `data/keywords_100k.txt`, mỗi dòng gồm `từ khóa<Tab>tần suất`.
- Xếp hạng: tần suất giảm dần, đồng hạng theo thứ tự từ điển.
- Chuỗi nhập được đổi về chữ thường và bỏ khoảng trắng hai đầu.
