# Kebijakan Privasi — QUOTES PAKPAK

**Terakhir diperbarui:** 8 Desember 2026  
**Nama Aplikasi:** QUOTES PAKPAK  
**ID Paket (`applicationId`):** `com.gplonly.quotespakpak`

Kebijakan Privasi ini menjelaskan bagaimana aplikasi **QUOTES PAKPAK** menangani data pengguna. Dokumen ini disusun sesuai dengan implementasi teknis aplikasi dan deklarasi *App Content* serta *Data Safety* di Google Play Console.

---

## 1. Aplikasi Luring (Offline-First), Tanpa Akun, Tanpa Login
- Aplikasi dapat digunakan langsung sepenuhnya tanpa pendaftaran akun, nama, email, nomor telepon, atau kata sandi.
- Seluruh koleksi **Quotes Pakpak**, **Umpama Pakpak**, **Pantun Pakpak**, beserta editor gambar **Studio Karya** berjalan **100% secara luring (offline)** langsung di perangkat Anda tanpa pemrosesan AI cloud maupun pengiriman berkas ke server eksternal.
- Data favorit, folder koleksi pribadi, proyek desain **Studio Karya**, serta preferensi pengingat harian disimpan **secara lokal di perangkat Anda** menggunakan **Room Database**, berkas internal aplikasi, dan **Jetpack DataStore**.
- Aplikasi **tidak** mengumpulkan data pribadi pengguna ke server mana pun dan tidak menggunakan layanan analitik atau basis data cloud pihak ketiga.

## 2. Akses Media, Studio Karya, dan Izin Perangkat
- **Pemilih Foto Android (*Photo Picker*):** Saat Anda memilih foto galeri di **Studio Karya** atau **Poster Studio**, aplikasi memakai Pemilih Foto resmi sistem Android (`PickVisualMedia`) yang hanya memberi akses sementara ke foto yang Anda pilih, tanpa izin membaca seluruh galeri (`READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES`).
- **Penyimpanan & Ekspor Karya (PNG / JPG):** Hasil karya yang Anda simpan ke galeri menggunakan **MediaStore API** (Android 10+) atau **Storage Access Framework** (Android 7–9) tanpa izin penyimpanan luas.
- **Notifikasi (`POST_NOTIFICATIONS`):** Opsional dan hanya diminta jika Anda mengaktifkan pengingat kutipan harian pada Android 13 ke atas.

## 3. Layanan Iklan (Google AdMob)
- Aplikasi menggunakan **Google Mobile Ads (AdMob)** untuk menayangkan iklan secara terbatas dan tidak mengganggu ruang kerja editor (Banner di bagian bawah Beranda, Native Ad di daftar koleksi, dan Interstitial dengan jeda aman pada layar acak).
- Google AdMob dapat memproses pengenal iklan perangkat (*Advertising ID*), alamat IP, interaksi iklan, dan data diagnostik standar SDK Google untuk menayangkan iklan dan mencegah penipuan sesuai Kebijakan Privasi Google.
- Jika ID unit iklan produksi tidak dikonfigurasi pada build tertentu, inisialisasi dan pemuatan iklan dilewati secara aman.

## 4. Keamanan & Penghapusan Data Lokal
- Aplikasi hanya menggunakan izin minimal (`INTERNET` dan `ACCESS_NETWORK_STATE` untuk SDK iklan AdMob, serta `POST_NOTIFICATIONS` bila diaktifkan pengguna).
- Seluruh aset gambar yang diimpor ke dalam proyek desain disimpan di ruang penyimpanan privat aplikasi dan dibersihkan otomatis saat proyek dihapus.
- Anda dapat menghapus seluruh data lokal kapan saja melalui pengaturan **Hapus Data Aplikasi** di sistem Android atau dengan mencopot pemasangan aplikasi.
