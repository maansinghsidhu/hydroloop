# Kebijakan Privasi — HydroLoop (`com.northfield.hydroloop`)

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Arsitektur Berbasis Offline
HydroLoop beroperasi 100% offline secara default. Semua perhitungan lantai radiant, tata letak jalur PEX, zona manifold, dan jadwal penyeimbangan disimpan secara lokal di perangkat Anda menggunakan Android Room dan Preferences DataStore. HydroLoop meminta **nol izin runtime sensitif** (tanpa lokasi, kontak, mikrofon, atau akses penyimpanan luas).

## 2. Sinkronisasi Cloud Opsional & Autentikasi (Pro)
Jika Anda secara opsional masuk dengan Google di Pengaturan untuk mengaktifkan cadangan multi-perangkat:
- Autentikasi ditangani melalui Google Credential Manager dan Firebase Authentication (tenant Identity Platform `hydroloop-kpk3z`).
- Cadangan pekerjaan hidronik dan preferensi Anda disimpan secara ketat di bawah jalur pengguna pribadi Anda di Cloud Firestore (database `hydroloop`) dan tidak pernah dibagikan kepada pihak ketiga atau digunakan untuk periklanan.
- Anda dapat keluar atau menghapus data yang disinkronkan kapan saja dari Pengaturan.

## 3. Asisten Foto-ke-Keseimbangan AI Opsional (Pro)
Saat Anda secara eksplisit memilih foto manifold atau denah menggunakan Pemilih Foto Android untuk ekstraksi zona AI, gambar yang dipilih dan konteks prompt dikirimkan melalui TLS ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk menghasilkan rekomendasi zona radiant Anda.

## 4. Langganan & Pembayaran
Langganan dalam aplikasi dan pembukaan kunci seumur hidup diproses secara aman oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan informasi kartu kredit atau rekening bank.

## 5. Kontak
Pertanyaan atau permintaan penghapusan data: **support@northfieldsoftware.co.uk**
