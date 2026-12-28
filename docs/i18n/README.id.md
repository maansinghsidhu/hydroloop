# HydroLoop — Pembagi Jalur Lantai Radiant & Pengatur Manifold

**HydroLoop** (`com.northfield.hydroloop`) adalah alat teknik Android komersial yang mengutamakan offline, dibuat untuk teknisi HVAC hidronik, pemasang lantai radiant, dan estimator mekanis.

## Fitur Utama
- **Kanvas Pipa PEX Serpentine Interaktif**: Kontrol jarak `6\"`, `9\"`, dan `12\"` langsung dengan sirkuit pembagi warna otomatis yang dibatasi pada `250–300 kaki` untuk PEX penghalang O2 `1/2\"` dan `5/8\"`.
- **Mesin Pelat & Glikol Hidronik**: Menghitung kapasitas lantai BTU/hr·ft² di seluruh konstruksi pelat di atas tanah, tuang tipis, dan staple-up balok, nilai R penutup lantai, GPM yang diperlukan, kehilangan head Hazen-Williams, dan putaran katup penyeimbang manifold.
- **Dial Penyeimbang Flow-Meter Manifold**: Dek dial penyeimbang port-demi-port visual dengan target kalibrasi seperempat putaran.
- **Widget Beranda Glance**: Tabel penyeimbangan ruang boiler langsung di layar utama Android.
- **Ekspor Daftar Potong Instan**: CSV offline, berbagi daftar potong manifold teks biasa, dan ekspor jadwal pompa & jalur PDF bermerek Pro.
- **HydroLoop Pro**: Pustaka pekerjaan multi-bangunan, preset campuran glikol, matriks perbandingan biaya jarak, penganalisis foto manifold/denah Firebase AI Logic (`gemini-2.5-flash`), dan pencadangan Firebase Auth + Firestore terenkripsi opsional.

## Jaminan Privasi
| Kategori Data | Mode Offline Gratis | Sinkronisasi Cloud Pro / AI Opsional |
|---|---|---|
| Proyek Zona & Manifold | Disimpan secara lokal di Room + DataStore | Firestore tercakup pengguna terenkripsi (`hydroloop`) saat masuk |
| Iklan & Pelacak | Tanpa iklan, tanpa SDK iklan pihak ketiga | Tanpa iklan, tanpa SDK iklan pihak ketiga |
| Izin | Tanpa izin runtime sensitif | Pemilih Foto Android (tidak perlu izin penyimpanan) |

## Bangun Dari Sumber
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
