# 🏥 Sistem Antrian Rawat Jalan (J2ME)

Aplikasi mobile berbasis **Java ME (J2ME)** yang dirancang untuk mengelola proses pendaftaran dan antrian pasien di layanan rawat jalan secara efisien.

## 🛠️ Prasyarat Sistem

Sebelum menjalankan proyek ini, pastikan perangkat Anda telah terpasang:

1.  **Java Development Kit (JDK) 8**: J2ME membutuhkan kepatuhan pada Java versi lama (disarankan JDK 1.8).
2.  **Apache Ant**: Digunakan sebagai *build tool* untuk mengotomatisasi kompilasi dan pengemasan file JAR.
3.  **Sun Java Wireless Toolkit (WTK) 2.5.2**: Toolkit utama untuk pengembangan J2ME (emulator dan pustaka standar).

## 🚀 Cara Menjalankan

Ikuti langkah-langkah berikut secara berurutan:

### 1. Konfigurasi Path WTK
Buka file `build.xml` di root direktori dan pastikan properti `wtk.home` mengarah ke lokasi instalasi WTK Anda:
```xml
<property name="wtk.home" value="C:\WTK2.5.2" />
```

### 2. Build Proyek
Buka terminal atau command prompt di direktori utama proyek, lalu jalankan perintah:

```bash
# Membersihkan hasil build sebelumnya
ant clean

# Melakukan kompilasi dan membungkus aplikasi ke file JAR
ant build
```

Setelah proses selesai, file executable akan tersedia di folder `bin/` dalam format `RawatJalan.jar` dan `RawatJalan.jad`.

### 3. Menjalankan Aplikasi
Anda dapat menjalankan aplikasi menggunakan salah satu cara berikut:

**A. Menggunakan Terminal (Command Line)**
Jalankan perintah berikut (sesuaikan path emulator jika berbeda):
```bash
C:\WTK2.5.2\bin\emulator.exe -Xdescriptor:bin/RawatJalan.jad
```

**B. Menggunakan Wireless Toolkit (GUI)**
1. Buka **KToolbar** dari Sun Java WTK.
2. Pilih **Open Project**.
3. Arahkan ke folder proyek ini.
4. Klik tombol **Run**.

---
*Catatan: Pastikan environment variable untuk Java dan Ant sudah terdaftar di sistem PATH Anda agar perintah dapat dijalankan dari mana saja.*
