# Panduan Google AdMob & Rilis Google Play Store — QUOTES PAKPAK

Dokumen ini melengkapi ringkasan privasi (`PRIVACY_POLICY.md`) dan daftar periksa rilis (`PLAY_CONSOLE_CHECKLIST.md`).

## 1. Google AdMob (Build Debug vs Release)
- Build **Debug** otomatis menggunakan Test App ID & Test Ad Unit ID resmi Google AdMob agar aman selama pengembangan.
- Untuk build **Release Play Store**, tetapkan environment variable berikut melalui **panel Secrets AI Studio** atau berkas `.env` di root proyek (jika membangun secara lokal setelah ekspor ZIP):
  - `ADMOB_APP_ID` *(wajib diisi ID App AdMob produksi Anda sebelum unggah ke Play Console agar tidak memakai ID uji bawaan)*
  - `ADMOB_BANNER_ID`
  - `ADMOB_NATIVE_ID`
  - `ADMOB_INTERSTITIAL_ID`
- Jika salah satu ID unit iklan produksi belum diisi pada build release, pemuatan slot iklan terkait akan dilewati secara aman tanpa crash.

## 2. Konfigurasi Build & Kebijakan Google Play
- `applicationId`: `com.gplonly.quotespakpak` (`versionCode = 2`, `versionName = "1.1.0"`)
- `minSdk`: 24, `targetSdk`: 36
- Minifikasi **R8** (`isMinifyEnabled = true`), **Resource Shrinking** (`isShrinkResources = true`), dan penyelarasan native `.so` 16 KB sudah terverifikasi.
- Izin minimal: hanya `INTERNET`, `ACCESS_NETWORK_STATE`, dan `POST_NOTIFICATIONS` (diminta hanya jika pengguna mengaktifkan notifikasi harian). Izin `FOREGROUND_SERVICE` bawaan dependensi pihak ketiga dihapus via manifest merger (`tools:node="remove"`), dan aplikasi tidak memakai izin penyimpanan massal (`READ_EXTERNAL_STORAGE`/`READ_MEDIA_IMAGES`).
