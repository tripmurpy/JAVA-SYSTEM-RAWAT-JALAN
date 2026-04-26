# PROJECT CONTEXT — Sistem Rawat Jalan (Outpatient Clinic)

## Ringkasan
Aplikasi manajemen rawat jalan untuk rumah sakit. Target: Android (dijalankan via emulator oleh dosen). Tujuan akhir: production-ready, bisa digunakan di HP dosen.

---

## Tech Stack
- **Platform:** Android (Java)
- **Storage:** SQLite (lokal, fully offline)
- **UI:** Android native (XML layout + Activity/Fragment)
- **Target runtime:** Android Emulator (AVD)

---

## Tim & Workflow
- 2 developer
- Sequential: **Dev 1 selesaikan backend → baru Dev 2 mulai frontend**
- Backend = Model + Storage + Service layer
- Frontend = Activity/Fragment + Controller/ViewModel

---

## Arsitektur (5 Layer)
```
UI (Activity/Fragment)
    ↓
Controller / ViewModel
    ↓
Service (business logic)
    ↓
Model (data class)
    ↓
Storage (SQLite / DAO)
```

---

## Fitur & Role

### Role: Staff Rumah Sakit
- Login
- Tambah / edit / hapus data pasien
- Assign dokter ke pasien
- Assign ruangan ke pasien
- Input diagnosa (kode ICD-10)
- Lihat daftar pasien & detail

### Role: Pasien
- Login
- Dashboard sederhana
- Lihat hasil pemeriksaan (diagnosa, dokter, ruangan)

> Pasien **tidak bisa** self-assign dokter atau ruangan — semua dikelola staff.

---

## Model Utama
| Model | Keterangan |
|-------|-----------|
| `Pasien` | Data pasien, nomor RM auto-generate (`RM-YYYYMMDD-XXX`) |
| `Dokter` | Data dokter |
| `Ruangan` | Data ruangan/poli |
| `Penyakit` | Diagnosa dengan kode ICD-10 |
| `Asuransi` | Data asuransi pasien |
| `Kunjungan` | Record kunjungan: pasien + dokter + ruangan + diagnosa |
| `User` | Akun login, terhubung ke role (staff/pasien) |

---

## Terminologi
Semua nama variabel, komentar, dan UI menggunakan **Bahasa Indonesia**.

Contoh:
- `NomorRM` bukan `PatientID`
- `Kunjungan` bukan `Visit`
- `Ruangan` bukan `Room`

---

## Prinsip Coding
- Simple, minimal, tidak over-engineered
- Satu class = satu tanggung jawab
- Tidak ada fitur yang belum diminta
- Tidak ada abstraksi prematur

---

## Status
- [ ] Backend (Model + Storage + Service) — **belum mulai**
- [ ] Frontend (Activity + Controller) — menunggu backend
- [ ] Testing di emulator
- [ ] Serah terima ke dosen

---

## Urutan Build yang Disarankan
1. Model classes (POJO)
2. Database helper + skema SQLite
3. DAO / Storage layer per entitas
4. Service layer (business logic)
5. ViewModel / Controller
6. Activity + XML layout
7. Navigasi & integrasi antar screen
8. Testing end-to-end di emulator

---

## Catatan untuk Claude
- Selalu tanya kalau ada ambiguitas soal fitur
- Jangan tambah fitur di luar scope di atas
- Jawaban singkat dan langsung
- Code: Java Android, bukan J2ME
- Storage: SQLite, bukan RMS
- Semua terminologi dalam Bahasa Indonesia