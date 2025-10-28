#!/bin/bash

# 在 Azure VM 上清理重複的 ApiController 檔案的腳本
# 直接在 lhu-backend 目錄中執行此腳本

echo "=== 清理重複的 ApiController 檔案 ==="
echo "工作目錄: $(pwd)"
echo ""

# 1. 列出所有 ApiController 相關檔案
echo "步驟 1: 查找所有 ApiController 相關檔案"
find . -name "*ApiController*" -type f

echo ""

# 2. 刪除源代碼中的 ApiController 檔案
echo "步驟 2: 刪除源代碼中的重複檔案"
find ./src -name "*ApiController.java" -type f -delete
echo "✅ 源代碼中的 ApiController.java 檔案已刪除"

# 3. 清理編譯後的 class 檔案
echo ""
echo "步驟 3: 清理編譯後的 class 檔案"
find ./build -name "*ApiController.class" -type f -delete 2>/dev/null || true
find ./bin -name "*ApiController.class" -type f -delete 2>/dev/null || true
echo "✅ 編譯後的 ApiController.class 檔案已刪除"

# 4. 再次確認沒有殘留檔案
echo ""
echo "步驟 4: 確認清理結果"
REMAINING=$(find . -name "*ApiController*" -type f 2>/dev/null | wc -l)
if [ "$REMAINING" -eq 0 ]; then
    echo "✅ 所有 ApiController 相關檔案已完全清理"
else
    echo "⚠️  還有 $REMAINING 個檔案殘留："
    find . -name "*ApiController*" -type f
fi

# 5. 列出現有的控制器檔案
echo ""
echo "步驟 5: 現有的控制器檔案列表"
find ./src -name "*Controller.java" -type f | sort

echo ""
echo "=== 清理完成 ==="
echo "現在可以重新編譯應用程式"
