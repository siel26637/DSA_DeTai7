# Đề tài 7: Gợi ý tự hoàn thành từ khóa

**Tên nhóm:** ...

## Thành viên
| MSSV | Họ và tên | Phần việc |
| Lê Chấn Phát | 25133053 | Standard Trie, tích hợp |
| Đoàn Đức Tín | 25133073 | Heap, Top-k |
| Phạm Quốc Việt | 25133083 | Compressed Trie |
| Nguyễn Hoàng Gia Bảo | 25133008 | Dữ liệu, demo, benchmark |

## Cấu trúc
- `src/model`: KeywordEntry, AutocompleteEngine, TextNormalizer
- `src/core/trie`: TrieNode, StandardTrie
- `src/core/heap`: TopKSuggestor (bản tạm, chờ TV2)
- `src/io_ui`: DataLoader, AppDemo, BenchmarkRunner (TV4)
- `test`: kiểm thử
- `data`: dữ liệu từ khóa

## Chạy kiểm thử (JDK 11 trở lên)
Linux, macOS, Git Bash:

    javac -encoding UTF-8 -d out $(find src test -name "*.java")
    java -cp out StandardTrieTest

PowerShell:

    javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src,test -Filter *.java).FullName
    java -cp out StandardTrieTest

## Khởi tạo Git

    git init -b main
    git add .
    git commit -m "Khung du an va StandardTrie"
    git remote add origin <URL-repo-cua-nhom>
    git push -u origin main
    git branch tin-heap
    git branch viet-radix
    git branch bao-io
    git push origin tin-heap viet-radix bao-io
