# AllInOneSMP - Plugin All-in-One cho Minecraft Server

Cài **1 plugin duy nhất** vào server Paper / Purpur / Spigot `1.21.x` là có đầy đủ tính năng của một server SMP hoàn chỉnh!

## Tính năng tích hợp sẵn
- **Kinh tế (Economy)**: Không cần cài Vault! Hỗ trợ `/money`, `/pay`, `/baltop`, `/eco`.
- **Spawn & Teleport**: `/setspawn`, `/spawn`, `/sethome`, `/home`, `/delhome`, `/homes`, `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/back`, `/rtp` (có đếm ngược & tự hủy khi di chuyển).
- **Bảo vệ đất (Land Claim)**: `/claim` (bảo vệ chunk hiện tại, có thể chỉnh phí), `/unclaim`, `/claims`, `/trust <người>`, `/untrust <người>`. Chống phá block, mở rương, nhấn nút, đánh thú nuôi/armor stand. Hiện ActionBar khi đi vào/ra vùng đất.
- **Cửa hàng GUI (`/shop`)**: Chia danh mục rõ ràng (Khoáng sản, Nông sản, Khối xây dựng, Thức ăn, Vật phẩm hiếm). Click trái mua 1, Shift+Click trái mua 64, Click phải bán 1, Shift+Click phải bán hết.
- **Scoreboard & Giao diện**: Scoreboard real-time (Tên, Tiền, Online, Kill/Death, Ping), format chat Member/Admin, thông báo vào/ra server.
- **Hỗ trợ tân thủ**: Tự tặng bộ đồ khởi đầu (First-join kit), báo tọa độ chết trong chat, lưu `/back` khi chết.
- **Tiện ích SMP**: Chặt cả cây khi ngồi (`Shift` + chặt gỗ), đào cả mạch quặng khi ngồi (`Shift` + đào quặng), bảo vệ Spawn & tắt PvP ở Spawn.
- **Công cụ Admin & Player**: `/gm`, `/gmc`, `/gms`, `/heal`, `/feed`, `/fly`, `/invsee`, `/ec`, `/wb`, `/trash`, `/smp reload`.
- **Tự động lưu dữ liệu**: Lưu YAML mỗi 5 phút (`data.yml`, `claims.yml`).

## Cách build thành file `.jar`
Yêu cầu máy có cài **Java 21 (JDK 21)** và **Maven** (cần kết nối mạng lần đầu để tải `paper-api`).

### Trên Windows
1. Giải nén file `AllInOneSMP-1.0.0.zip`.
2. Nhấp đúp chạy file `build.bat` (hoặc mở CMD trong thư mục dự án và gõ `mvn clean package`).
3. Lấy file `target/AllInOneSMP-1.0.0.jar` bỏ vào thư mục `plugins/` của server Minecraft.

### Trên Linux / macOS
```bash
chmod +x build.sh
./build.sh
```

## Thiết lập nhanh khi mới cài vào server
1. Khởi động server để plugin tự tạo thư mục `plugins/AllInOneSMP/config.yml`.
2. Vào game với quyền OP, đứng tại khu vực trung tâm và gõ `/setspawn`.
3. Xong! Người chơi mới vào là có thể chơi SMP ngay.
