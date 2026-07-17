# Java WebSocket Chat - Versi Windows/VPN

Aplikasi demo WebSocket sederhana menggunakan Java.

## Port yang digunakan
- HTTP / halaman browser: `8080`
- WebSocket / koneksi realtime chat: `8887`

Jika diakses dari laptop teman melalui LAN/VPN, Windows Firewall di laptop server harus mengizinkan:
- TCP 8080
- TCP 8887

## Cara menjalankan di Windows
1. Double click `compile.bat`
2. Setelah compile berhasil, double click `run.bat`
3. Buka browser di laptop server:
   - `http://localhost:8080`

## Jika menggunakan VPN
Misalnya IP VPN server adalah `10.8.0.13`, maka laptop client membuka:

`http://10.8.0.13:8080`

Klik **Connect**. Browser akan otomatis menghubungkan WebSocket ke:

`ws://10.8.0.13:8887`

## Struktur singkat
- `src/main/java/app/WebSocketApp.java` : server HTTP + server WebSocket
- `src/main/resources/public/index.html` : tampilan halaman chat
- `src/main/resources/public/app.js` : logika koneksi WebSocket browser
- `.deps` : library Java-WebSocket dan SLF4J
- `compile.bat` : compile project di Windows
- `run.bat` : menjalankan server di Windows

## Catatan penting
Server sudah diatur menggunakan `0.0.0.0`, sehingga bisa menerima koneksi dari localhost, LAN, maupun VPN.
