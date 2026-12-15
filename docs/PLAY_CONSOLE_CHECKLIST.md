# Daftar Periksa Publikasi Google Play Console — QUOTES PAKPAK

Dokumen ini merangkum konfigurasi teknis yang sudah diterapkan di kode sumber beserta panduan isian formulir di **Google Play Console** agar proses rilis AAB berjalan mulus tanpa peringatan.

---

## 1. Kesiapan Teknis di Kode Sumber (Sudah Diterapkan)
- **Target API & Kompatibilitas:** `minSdk = 24`, `targetSdk = 36` (Android 16), mendukung layar kompak hingga tablet/foldable (`NavigationBar` + `NavigationRail`), *edge-to-edge* dengan `WindowInsets` aman, dan *Predictive Back* (`enableOnBackInvokedCallback="true"`).
- **16 KB Page Size (Wajib Android 15+/16):** Seluruh pustaka native `.so` (`arm64-v8a` dan `x86_64`) terverifikasi memiliki alignment `0x4000` (16 KB).
- **Minimal Permissions:** Hanya `INTERNET`, `ACCESS_NETWORK_STATE`, dan `POST_NOTIFICATIONS` (runtime saat pengguna menyalakan pengingat harian). Tidak ada `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, maupun `FOREGROUND_SERVICE` yang tidak terpakai.
- **Arsitektur Luring Murni:** Seluruh korpus literasi Pakpak dan editor gambar Studio Karya berjalan 100% di perangkat tanpa ketergantungan server luar.
- **Keamanan & R8:** `isMinifyEnabled = true`, `isShrinkResources = true`, `dependenciesInfo { includeInBundle = true }`, 0 hardcoded secrets di APK/kode, dan seluruh intent eksternal/Photo Picker dilindungi `runCatching`.
- **Anti-ANR & Pre-Launch Safety:** `BroadcastReceiver` widget dan notifikasi dibatasi `withTimeoutOrNull(8_000L)` pada `goAsync()`.

---

## 2. Langkah Sebelum Build AAB Release (`.aab`)
1. Tetapkan environment variables berikut (di panel **Secrets** atau berkas `.env` lokal sebelum membangun rilis):
   - `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_NATIVE_ID`, `ADMOB_INTERSTITIAL_ID` (ID produksi AdMob **bukan** ID uji).
2. Siapkan upload keystore (`.jks`) melalui Android Studio (**Build -> Generate Signed Bundle / APK -> Android App Bundle**) atau variabel `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`.
3. Unggah berkas deobfuscation R8 (`app/build/outputs/mapping/release/mapping.txt`) di Play Console (**App bundle explorer / Release -> Upload ReTrace mapping file**) agar peringatan kode ter-obfuscate hilang.

---

## 3. Jawaban Formulir *App Content* di Google Play Console
- **Privacy Policy:** Hosting `docs/PRIVACY_POLICY.md` ke halaman web publik (mis. situs web atau landing page resmi Anda) lalu tempelkan URL-nya di Play Console.
- **App Access:** Pilih **All functionality in my app is available without any access restrictions** (aplikasi berjalan penuh tanpa akun/login).
- **Ads:** Pilih **Yes, my app contains ads** (Google AdMob).
- **Advertising ID:** Pilih **Yes** (karena SDK Google AdMob memakai `AD_ID` untuk menayangkan iklan).
- **Data Safety:**
  - *Does your app collect or share any of the required user data types?* -> **Yes** (hanya karena SDK **Google AdMob** memproses Device or other IDs, App interactions, dan Diagnostics untuk tujuan *Advertising or marketing*, *Analytics*, dan *Fraud prevention*; pengembang sendiri tidak mengumpulkan data pribadi apa pun).
  - *Is all user data encrypted in transit?* -> **Yes**.
  - *Account creation / deletion:* Tidak berlaku karena aplikasi tidak memiliki fitur pembuatan akun.
- **Photo & Video Permissions / Foreground Service:** Tidak perlu deklarasi khusus karena aplikasi memakai Android Photo Picker (tanpa izin penyimpanan massal) dan tidak memakai `FOREGROUND_SERVICE`.
