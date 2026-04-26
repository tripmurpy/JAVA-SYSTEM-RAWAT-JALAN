# Class Model (Data Holder) Design
**Date**: 2026-04-20
**Module**: Sistem Rawat Jalan (Java PBO / J2ME)

## Overview
Desain struktur `Data Holder` (Class Model) untuk menyimpan informasi utama dalam sistem manajemen antrian rumah sakit / klinik. Class ini menerapkan konsep Object-Oriented Programming (PBO) di mana saling keterkaitan direpresentasikan dalam wujud instansiasi Objek (misal: `Pembayaran` memiliki objek `HasilPeriksa`).

## Components / Class Properties

1. **Pasien** (Comprehensive)
   - `idPasien` (String)
   - `nama` (String)
   - `noTelepon` (String)
   - `alamat` (String)
   - `tanggalLahir` (String)
   - `riwayatAlergi` (String)
   - `golonganDarah` (String)

2. **Dokter** (Standard)
   - `idDokter` (String)
   - `nama` (String)
   - `spesialisasi` (String)
   - `hariPraktek` (String)
   - `jamPraktek` (String)

3. **Antrian** (Standard - Object Oriented)
   - `idAntrian` (String)
   - `pasien` (Object `Pasien`)
   - `dokter` (Object `Dokter`)
   - `tanggal` (String)
   - `noUrut` (int)
   - `status` (String - contoh: Menunggu, Diperiksa, Selesai)

4. **HasilPeriksa** (Basic)
   - `idHasil` (String)
   - `antrian` (Object `Antrian`)
   - `diagnosa` (String)
   - `resepObat` (String)

5. **Pembayaran** (Standard)
   - `idPembayaran` (String)
   - `hasilPeriksa` (Object `HasilPeriksa`)
   - `totalBiaya` (double/int)
   - `metodePembayaran` (String - contoh: Tunai, Asuransi)
   - `statusLunas` (boolean)

## Data Flow
- Pasien didaftarkan dengan biodatanya.
- Dokter dijadwalkan dengan spesialisasi tertentu.
- Sistem membuat **Antrian** yang mengikat 1 Pasien ke 1 Dokter.
- Setelah diperiksa, sistem mengisi **HasilPeriksa** berdasarkan Antrian tersebut.
- Pasien diarahkan ke kasir, di mana **Pembayaran** dibuat berdasarkan data dari `HasilPeriksa` sebelumnya.
