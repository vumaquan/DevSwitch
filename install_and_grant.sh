#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PKG="com.maquan.devswitch"

# Tự động tìm file APK ở thư mục hiện tại hoặc thư mục dist/
if [ -f "$SCRIPT_DIR/DevSwitch-v1.1.0-release.apk" ]; then
  APK_PATH="$SCRIPT_DIR/DevSwitch-v1.1.0-release.apk"
elif [ -f "$SCRIPT_DIR/dist/DevSwitch-v1.1.0-release.apk" ]; then
  APK_PATH="$SCRIPT_DIR/dist/DevSwitch-v1.1.0-release.apk"
else
  APK_PATH="$(find "$SCRIPT_DIR" -maxdepth 2 -name "DevSwitch-*.apk" | sort | tail -n 1 || true)"
fi

if [ -z "${APK_PATH:-}" ] || [ ! -f "$APK_PATH" ]; then
  echo "❌ Không tìm thấy file DevSwitch-*.apk."
  echo "👉 Hãy tải file DevSwitch-v1.1.0-release.apk từ GitHub Releases đặt cùng thư mục với script này."
  exit 1
fi

# Tự động tìm công cụ adb (hỗ trợ cả trường hợp đặt chung trong thư mục platform-tools)
if [ -x "$SCRIPT_DIR/adb" ]; then
  ADB="$SCRIPT_DIR/adb"
elif [ -x "$SCRIPT_DIR/platform-tools/adb" ]; then
  ADB="$SCRIPT_DIR/platform-tools/adb"
elif command -v adb >/dev/null 2>&1; then
  ADB="adb"
elif [ -x "$HOME/Library/Android/sdk/platform-tools/adb" ]; then
  ADB="$HOME/Library/Android/sdk/platform-tools/adb"
elif [ -x "$HOME/Android/Sdk/platform-tools/adb" ]; then
  ADB="$HOME/Android/Sdk/platform-tools/adb"
else
  echo "❌ Không tìm thấy công cụ adb trên máy."
  echo "👉 Trên macOS, cài nhanh bằng lệnh: brew install --cask android-platform-tools"
  echo "   Hoặc tải platform-tools từ Google rồi đặt file script & APK vào cùng thư mục platform-tools."
  exit 1
fi

echo "📱 Đang kiểm tra thiết bị Android kết nối qua ADB..."
"$ADB" devices

DEVICE_COUNT=$("$ADB" devices | awk 'NR>1 && $2=="device" {count++} END {print count+0}')
if [ "$DEVICE_COUNT" -eq 0 ]; then
  echo "⚠️  Chưa phát hiện thiết bị ADB nào ở trạng thái 'device'."
  echo "   1. Bật tạm Chế độ nhà phát triển & Gỡ lỗi USB trên điện thoại"
  echo "   2. Cắm cáp USB vào máy tính và bấm 'Cho phép' (Allow) trên điện thoại"
  echo "   3. Trên Samsung One UI: nếu bật 'Trình tự động chặn (Auto Blocker)', hãy tạm tắt lúc cài lần đầu rồi bật lại sau."
  exit 1
fi

echo "📦 Đang cài đặt: $(basename "$APK_PATH")..."
"$ADB" install -r "$APK_PATH"

echo "🔑 Đang cấp quyền WRITE_SECURE_SETTINGS (1 lần duy nhất)..."
"$ADB" shell pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS

echo "✅ Đang xác minh quyền đã cấp..."
GRANTED=$("$ADB" shell dumpsys package "$PKG" | grep -E "android.permission.WRITE_SECURE_SETTINGS: granted=true" || true)
if [ -n "$GRANTED" ]; then
  echo "🎉 HOÀN TẤT! DevSwitch đã sẵn sàng hoạt động 1 chạm."
  echo "👉 Quyền sẽ được lưu vĩnh viễn kể cả khi tắt Developer Mode và khởi động lại máy."
else
  echo "⚠️  Không xác nhận được quyền WRITE_SECURE_SETTINGS. Hãy kiểm tra Auto Blocker / Knox trên máy."
  exit 1
fi
