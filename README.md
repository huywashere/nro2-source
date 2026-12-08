# nro2-source

Mã nguồn Java của máy chủ game Ngọc Rồng Online (dự án NetBeans/Ant).

## Cấu trúc

- `src/`: mã nguồn máy chủ.
- `data/`: tài nguyên game dùng lúc chạy, cần đặt riêng khi triển khai (không lưu trong Git vì có hơn 69.000 file, khoảng 570 MB).
- `lib/`: thư viện Java.
- `nbproject/`, `build.xml`: cấu hình NetBeans/Ant.
- `compile-src.ps1`, `run.bat`: biên dịch và chạy trên Windows.

Sao chép `Config.properties.example` thành `Config.properties` rồi điền thông số máy chủ và cơ sở dữ liệu của bạn. File cấu hình thực tế không được lưu trong Git.
