# DevSwitch

**Ứng dụng bật/tắt 1 chạm toàn bộ Developer Mode, USB Debugging, Wi-Fi Debugging và Quyền trợ năng (Accessibility) — tối ưu cho Samsung Galaxy Z Fold 8 & các máy Android 11+.**

Giúp bạn **tắt triệt để chỉ với 1 nút bấm trên màn hình chính** trước khi mở các ứng dụng ngân hàng & bảo mật tại Việt Nam (**MB Bank, VCB Digibank, Techcombank, BIDV, VietinBank, ACB, VPBank, MoMo, VNeID...**) và bật lại toàn bộ chỉ bằng 1 chạm khi cần dev hoặc chơi game (tự động khôi phục các dịch vụ trợ năng như **ZFold8 GamePad**).

> **Tải bản cài đặt mới nhất (APK đã ký):** [GitHub Releases](https://github.com/vumaquan/DevSwitch/releases/latest)

---

## Tính năng nổi bật

- **1 chạm tắt triệt để về trạng thái An toàn ngân hàng (OFF)**:
  - Tự động sao lưu rồi tắt sạch **Quyền trợ năng (Accessibility)** (`enabled_accessibility_services = ""`, `accessibility_enabled = 0`) — giải quyết cảnh báo Accessibility trên MB Bank và nhiều app ngân hàng khác.
  - Tắt **Wi-Fi Debugging** (`adb_wifi_enabled = 0`).
  - Tắt **USB Debugging** (`adb_enabled = 0` trên cả `Settings.Global` và `Settings.Secure`).
  - Xóa sạch cờ debug phụ: `wait_for_debugger = 0`, `debug_app = null`, `debug_view_attributes = 0`, khôi phục `verifier_verify_adb_installs = 1`.
  - Tắt hoàn toàn **Chế độ nhà phát triển** (`development_settings_enabled = 0`).
  - **Kiểm tra chéo 2 lượt**: tự đọc lại toàn bộ cờ hệ thống sau khi tắt để đảm bảo không có cờ nào bị sót.
  - **Ưu tiên an toàn**: chỉ cần *bất kỳ* cờ dev/debug/trợ năng nào đang bật, 1 chạm sẽ luôn **tắt sạch tất cả**.
- **1 chạm bật lại toàn bộ (ON)**:
  - Tự động bật lần lượt `Developer Mode` → `USB Debugging` → `Wi-Fi Debugging`.
  - Tự động **khôi phục lại các dịch vụ Quyền trợ năng đã sao lưu** (như **ZFold8 GamePad**). Có công tắc tùy chọn bật/tắt tự khôi phục và nút bật/tắt riêng Quyền trợ năng trong app.
- **2 Widget màn hình chính chuẩn One UI (hỗ trợ cả Cover Screen & Main Screen trên Galaxy Z Fold 8)**:
  - **Widget 1×1 (Nút 1 chạm)**: Hiển thị trực quan `SAFE / ALL OFF` (xanh ngọc), `DEV ON` hoặc `A11Y ON` (cam/vàng).
  - **Widget 4×1 (Thanh trạng thái)**: Hiển thị 4 chip trực tiếp `DEV`, `USB`, `Wi-Fi`, `A11Y` kèm nút bật/tắt 1 chạm.
- **Quick Settings Tile**: Thêm ô **Dev Mode** vào thanh vuốt nhanh (Quick Panel) của One UI để tắt nhanh ở bất kỳ đâu.
- **Thân thiện tuyệt đối với App Ngân hàng**:
  - **Không Root**, **Không Shizuku**, **Không Accessibility Service**, **Không xin quyền Internet hay Overlay**.
  - Đóng gói bản **Release APK (`isDebuggable = false`)**, thu gọn R8, dung lượng chỉ ~1.6 MB.

---

## Yêu cầu hệ thống

- Điện thoại Android 11 trở lên (`minSdk = 30`), thiết kế thích ứng đặc biệt cho **Samsung Galaxy Z Fold** (One UI).
- Máy tính (macOS / Windows / Linux) cài sẵn `adb` ([Android Platform Tools](https://developer.android.com/tools/releases/platform-tools)) để **cấp quyền 1 lần duy nhất** lúc cài đặt.

---

## Hướng dẫn cài đặt (Tiếng Việt — Chỉ cần làm 1 lần duy nhất)

> **Tại sao cần bước ADB 1 lần?**  
> Android không cho phép ứng dụng thường tự bật/tắt `Developer Mode`, `USB/Wi-Fi Debugging` hay `Accessibility`. Thay vì dùng Root hay Shizuku (vốn bị app ngân hàng chặn), DevSwitch chỉ dùng quyền chính chủ `WRITE_SECURE_SETTINGS` cấp 1 lần qua ADB. **Quyền này được Android lưu vĩnh viễn kể cả khi bạn tắt Developer Mode và khởi động lại máy.**

### Bước 1: Tải file cài đặt
1. Truy cập mục [**Releases**](https://github.com/vumaquan/DevSwitch/releases/latest).
2. Tải về file **`DevSwitch-v1.1.0-release.apk`** (và tải thêm `install_and_grant.sh` cho Mac/Linux hoặc `install_and_grant.bat` cho Windows đặt chung vào 1 thư mục nếu muốn cài tự động).

### Bước 2: Chuẩn bị trên điện thoại (Samsung Galaxy Z Fold 8 / Android)
1. Bật tạm chế độ nhà phát triển: vào **Cài đặt → Thông tin điện thoại → Thông tin phần mềm**, chạm **7 lần** vào **Số hiệu bản tạo (Build number)**.
2. Vào **Cài đặt → Cài đặt cho người phát triển** → bật tạm **Gỡ lỗi USB (USB Debugging)**.
3. **Lưu ý riêng cho máy Samsung One UI**: vào **Cài đặt → Bảo mật và quyền riêng tư → Trình tự động chặn (Auto Blocker)** và **tạm tắt** khi cắm cáp cài lần đầu *(sau khi cài xong bạn có thể bật lại Auto Blocker bình thường)*.
4. Cắm cáp USB nối điện thoại với máy tính. Khi màn hình điện thoại hiện thông báo *"Cho phép gỡ lỗi USB?"*, tích chọn **Luôn cho phép** rồi bấm **Cho phép (Allow)**.

### Bước 3: Cài APK & Cấp quyền `WRITE_SECURE_SETTINGS`

#### Cách A — Tự động bằng script (Khuyên dùng)

- **Trên macOS / Linux:** Mở Terminal tại thư mục chứa file đã tải và chạy:
  ```bash
  chmod +x install_and_grant.sh
  ./install_and_grant.sh
  ```
- **Trên Windows:** Nhấp đúp vào file **`install_and_grant.bat`** (đặt cùng thư mục với file `.apk`).

#### Cách B — Chạy lệnh ADB thủ công
```bash
adb install -r DevSwitch-v1.1.0-release.apk
adb shell pm grant com.maquan.devswitch android.permission.WRITE_SECURE_SETTINGS
```

*(Nếu dùng ADB trên macOS chưa có trong PATH, có thể cài nhanh bằng `brew install android-platform-tools`.)*

Khi thấy báo thành công, bạn có thể **rút cáp USB** — từ giờ trở đi không cần máy tính nữa!

### Bước 4: Đưa Widget 1 chạm ra màn hình chính Galaxy Z Fold 8
1. Mở ứng dụng **DevSwitch** trên điện thoại → kiểm tra dòng dưới cùng hiển thị **`WRITE_SECURE_SETTINGS: Đã sẵn sàng`**.
2. Chọn **Widget 1×1** (nút gọn) hoặc **Thanh 4×1** (xem trực tiếp 4 cờ `DEV`, `USB`, `Wi-Fi`, `A11Y`) để ghim thẳng lên màn hình hiện tại:
   - Gập máy rồi bấm ghim để đặt lên **màn hình ngoài (Cover Screen)**.
   - Mở máy rồi bấm ghim để đặt lên **màn hình chính (Main Screen)**.
   - Hoặc nhấn giữ khoảng trống trên màn hình chính One UI → **Widget** → tìm **DevSwitch**.
3. *(Tùy chọn)* Vuốt thanh thông báo xuống 2 lần → bấm biểu tượng bút (Sửa) → kéo ô **Dev Mode** lên thanh **Cài đặt nhanh (Quick Panel)**.

### Bước 5: Sử dụng hàng ngày
- **Trước khi mở app ngân hàng (MB Bank, VCB, Techcombank, BIDV, VNeID...)**: chạm 1 lần vào Widget cho tới khi hiện màu xanh ngọc **`SAFE / ALL OFF`** (`DEV OFF`, `USB OFF`, `Wi-Fi OFF`, `A11Y OFF`).
- **Khi cần dev hoặc chơi game cần trợ năng (ZFold8 GamePad)**: chạm lại 1 lần để bật toàn bộ.

---

## Câu hỏi thường gặp (FAQ)

- **Bật ON nhưng Wi-Fi Debugging không tự bật?**  
  Android chỉ cho phép bật `adb_wifi_enabled` khi điện thoại **đang kết nối Wi-Fi**. Nếu lúc bấm ON máy đang dùng 4G/5G, DevSwitch sẽ bật sẵn Dev Mode + USB Debugging, sau đó khi bạn vào lại Wi-Fi có thể bấm nút **"Bật lại Wi-Fi Debugging"** trong app (hoặc tắt/bật lại Widget).
- **Cập nhật phiên bản DevSwitch mới có phải cấp lại quyền ADB không?**  
  Không. Chỉ cần cài đè bản APK mới (`adb install -r` hoặc cài trực tiếp file APK cùng chữ ký), quyền `WRITE_SECURE_SETTINGS` vẫn được giữ nguyên.
- **Tại sao không dùng tính năng ẩn hẳn app khác trên máy không Root?**  
  Trên Android gốc chưa root, quyền tắt/ẩn hẳn package của app khác (`pm disable-user`) bị giới hạn ở mức hệ thống/Device Owner. Với MB Bank và đa số app ngân hàng VN, chỉ cần **tắt sạch Quyền trợ năng (Accessibility)** cùng Dev Mode qua DevSwitch là đã đăng nhập bình thường mà không cần gỡ hay ẩn app. Nếu cần tách biệt tuyệt đối, bạn có thể đặt app ngân hàng trong **Thư mục bảo mật (Secure Folder)** của Samsung.

---

## Tự build từ mã nguồn

1. Cài đặt JDK 17+ và Android SDK (`compileSdk = 34`).
2. *(Tùy chọn ký Release)* Tạo file `keystore.properties` ở thư mục gốc:
   ```properties
   storeFile=keystore/your-release.jks
   storePassword=your_store_password
   keyAlias=your_alias
   keyPassword=your_key_password
   ```
3. Chạy lệnh build & unit test:
   ```bash
   ./gradlew testReleaseUnitTest assembleRelease
   ```
   File APK tạo ra nằm tại `app/build/outputs/apk/release/`.

---

## Giấy phép

Phát hành theo giấy phép [MIT License](LICENSE).
