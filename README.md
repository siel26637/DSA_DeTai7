# Đề tài 7: Gợi ý tự hoàn thành từ khóa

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
