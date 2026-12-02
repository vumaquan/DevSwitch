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
- Một máy tính (Windows / macOS / Linux) + cáp USB để **cài và cấp quyền 1 lần duy nhất** (xem hướng dẫn cài ADB siêu dễ ngay bên dưới — người chưa dùng bao giờ cũng làm được trong 2 phút).

---

## Hướng dẫn cài đặt từ A–Z (Tiếng Việt — Chỉ cần làm 1 lần duy nhất)

> **Tại sao cần dùng máy tính (ADB) 1 lần đầu?**  
> Android không cho phép ứng dụng thường tự bật/tắt `Developer Mode`, `USB/Wi-Fi Debugging` hay `Accessibility`. Thay vì dùng Root hay Shizuku (dễ bị app ngân hàng chặn), DevSwitch chỉ xin 1 quyền chính chủ duy nhất là `WRITE_SECURE_SETTINGS` thông qua công cụ `ADB` của Google. **Sau khi cấp xong, quyền này được Android lưu vĩnh viễn kể cả khi bạn tắt Developer Mode và khởi động lại máy — từ đó trở đi không cần máy tính nữa.**

---

### Bước 1: Cài công cụ ADB trên máy tính (bỏ qua nếu máy bạn đã có ADB)

> **Mẹo kiểm tra nhanh:** Mở Terminal / Command Prompt và gõ `adb version`. Nếu hiện số phiên bản (ví dụ `Android Debug Bridge version 1.0.41`) nghĩa là máy đã có sẵn, bạn chuyển thẳng sang **Bước 2**.

#### Trên Windows (10 / 11) — chọn 1 trong 2 cách
- **Cách 1 (Nhanh nhất — 1 dòng lệnh):**
  1. Bấm nút **Start** → gõ `PowerShell` (hoặc `Terminal`) → mở lên.
  2. Dán lệnh sau và nhấn **Enter**:
     ```powershell
     winget install Google.PlatformTools
     ```
  3. **Đóng cửa sổ PowerShell lại rồi mở lại** (bắt buộc để Windows nhận lệnh `adb`).
- **Cách 2 (Không cần cài đặt — chỉ cần giải nén file ZIP):**
  1. Tải bộ công cụ chính chủ của Google tại đây: [platform-tools-latest-windows.zip](https://dl.google.com/android/repository/platform-tools-latest-windows.zip)
  2. Nhấp chuột phải vào file `.zip` vừa tải → chọn **Extract All (Giải nén)** → bạn sẽ có thư mục `platform-tools` chứa file `adb.exe`.
  3. Ở Bước 2 bên dưới, bạn chỉ cần **đặt file `.apk` và `install_and_grant.bat` vào chung trong thư mục `platform-tools`** này là script tự nhận `adb.exe` luôn!

*(Lưu ý cho máy Samsung trên Windows: nếu cắm cáp vào mà máy tính không thấy điện thoại, hãy cài thêm [Samsung Android USB Driver](https://developer.samsung.com/android-usb-driver) rồi rút cáp cắm lại.)*

#### Trên macOS — chọn 1 trong 2 cách
- **Cách 1 (Nếu máy đã có Homebrew):**
  1. Mở ứng dụng **Terminal** (bấm `Command + Space`, gõ `Terminal`, nhấn Enter).
  2. Chạy lệnh:
     ```bash
     brew install --cask android-platform-tools
     ```
- **Cách 2 (Không cần Homebrew — chỉ cần giải nén file ZIP):**
  1. Tải bộ công cụ chính chủ của Google tại đây: [platform-tools-latest-darwin.zip](https://dl.google.com/android/repository/platform-tools-latest-darwin.zip)
  2. Nhấp đúp file `.zip` để giải nén ra thư mục `platform-tools` (bên trong có file `adb`).
  3. Ở Bước 2 bên dưới, chỉ cần **đặt file `.apk` và `install_and_grant.sh` vào chung trong thư mục `platform-tools`** này là script tự tìm thấy `adb` ngay!

#### Trên Linux (Ubuntu / Debian)
```bash
sudo apt update && sudo apt install -y android-tools-adb
```

---

### Bước 2: Tải file cài đặt DevSwitch
1. Truy cập mục [**GitHub Releases**](https://github.com/vumaquan/DevSwitch/releases/latest).
2. Tải về 2 file đặt vào **cùng 1 thư mục** *(nếu bạn dùng Cách 2 tải ZIP ở Bước 1 thì bỏ thẳng vào trong thư mục `platform-tools`)*:
   - `DevSwitch-v1.1.0-release.apk`
   - `install_and_grant.bat` (nếu dùng Windows) **hoặc** `install_and_grant.sh` (nếu dùng macOS / Linux)

---

### Bước 3: Bật tạm Gỡ lỗi USB trên điện thoại
1. Trên điện thoại, vào **Cài đặt → Thông tin điện thoại → Thông tin phần mềm**, chạm **7 lần liên tiếp** vào dòng **Số hiệu bản tạo (Build number)** (nhập mã PIN nếu được hỏi) để mở mục cài đặt nhà phát triển.
2. Quay lại **Cài đặt**, kéo xuống cuối vào **Cài đặt cho người phát triển (Developer options)** → gạt bật **Gỡ lỗi USB (USB Debugging)**.
3. **Quan trọng với máy Samsung (One UI 6 / 7 / 8):** vào **Cài đặt → Bảo mật và quyền riêng tư → Trình tự động chặn (Auto Blocker)** và **tạm tắt** trong lúc cài lần đầu *(cài xong ở Bước 4 bạn có thể bật lại Auto Blocker bình thường)*.
4. Dùng cáp USB nối điện thoại với máy tính. Khi màn hình điện thoại bật hộp thoại *"Cho phép gỡ lỗi USB?"*, tích chọn **Luôn cho phép từ máy tính này** rồi bấm **Cho phép (Allow)**.

---

### Bước 4: Cài APK & Cấp quyền `WRITE_SECURE_SETTINGS` (1 lần duy nhất)

#### Cách A — Chạy script tự động (Dễ nhất, khuyên dùng)
- **Trên Windows:** Nhấp đúp chuột vào file **`install_and_grant.bat`**. Chờ hiện `[THANH CONG]` là xong!
- **Trên macOS / Linux:**
  1. Nhấp chuột phải vào thư mục chứa file → chọn **New Terminal at Folder** (hoặc mở Terminal rồi kéo thả thư mục vào sau chữ `cd `).
  2. Chạy 2 lệnh sau:
     ```bash
     chmod +x install_and_grant.sh
     ./install_and_grant.sh
     ```
  3. Chờ hiện `🎉 HOÀN TẤT!` là xong!

#### Cách B — Gõ 2 lệnh ADB thủ công (nếu không dùng script)
Mở Terminal / Command Prompt ngay tại thư mục chứa file `.apk` và chạy:
```bash
adb install -r DevSwitch-v1.1.0-release.apk
adb shell pm grant com.maquan.devswitch android.permission.WRITE_SECURE_SETTINGS
```
*(Nếu dùng file ZIP `platform-tools` trên macOS/Linux mà chưa cài vào PATH, đổi `adb` thành `./adb`.)*

Khi hoàn tất, bạn có thể **rút cáp USB** — từ giờ trở đi dùng hoàn toàn độc lập trên điện thoại!

---

### Bước 5: Đưa Widget 1 chạm ra màn hình chính Galaxy Z Fold 8
1. Mở ứng dụng **DevSwitch** trên điện thoại → kiểm tra dòng trạng thái hiển thị **`WRITE_SECURE_SETTINGS: Đã sẵn sàng`**.
2. Chọn **Widget 1×1** (nút gọn) hoặc **Thanh 4×1** (xem trực tiếp 4 cờ `DEV`, `USB`, `Wi-Fi`, `A11Y`) để ghim thẳng lên màn hình hiện tại:
   - Gập máy rồi bấm ghim để đặt lên **màn hình ngoài (Cover Screen)**.
   - Mở máy rồi bấm ghim để đặt lên **màn hình chính (Main Screen)**.
   - Hoặc nhấn giữ khoảng trống trên màn hình chính One UI → **Widget** → tìm **DevSwitch**.
3. *(Tùy chọn)* Vuốt thanh thông báo xuống 2 lần → bấm biểu tượng bút (Sửa) → kéo ô **Dev Mode** lên thanh **Cài đặt nhanh (Quick Panel)**.

---

### Bước 6: Sử dụng hàng ngày
- **Trước khi mở app ngân hàng (MB Bank, VCB, Techcombank, BIDV, VNeID...)**: chạm 1 lần vào Widget cho tới khi hiện màu xanh ngọc **`SAFE / ALL OFF`** (`DEV OFF`, `USB OFF`, `Wi-Fi OFF`, `A11Y OFF`).
- **Khi cần dev hoặc chơi game cần trợ năng (ZFold8 GamePad)**: chạm lại 1 lần để bật toàn bộ.

---

## Câu hỏi thường gặp (FAQ)

- **Chạy `adb devices` không thấy điện thoại hoặc báo `unauthorized`?**
  - Nếu báo `unauthorized`: nhìn vào màn hình điện thoại và bấm **Cho phép (Allow)** gỡ lỗi USB (nếu không thấy hộp thoại, rút cáp ra rồi cắm lại).
  - Nếu không hiện thiết bị nào: thử đổi dây cáp USB có truyền dữ liệu (một số dây chỉ sạc được), trên Windows hãy cài thêm [Samsung USB Driver](https://developer.samsung.com/android-usb-driver), và kiểm tra đã tạm tắt **Auto Blocker** trên Samsung chưa.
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
