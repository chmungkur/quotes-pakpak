# QUOTES PAKPAK

Aplikasi Android Native (100% Kotlin & Jetpack Compose) untuk melestarikan dan membagikan warisan sastra lisan Pakpak (*Quotes Pakpak*, *Umpama Pakpak*, dan *Pantun Pakpak*) secara **100% luring** dan **bebas iklan**.

## Arsitektur & Teknologi
- **UI:** Jetpack Compose + Material Design 3
- **Database Luring:** Room Database (`quotes`, `favorite_folders`, `quote_folder_cross_ref`)
- **Preferensi Lokal:** Jetpack DataStore Preferences
- **Studio Poster & Kreator:** Canvas native Android + Moshi serialization + Photo Picker tanpa izin penyimpanan
- **Notifikasi & Widget:** `AlarmManager` + `BroadcastReceiver` + `AppWidgetProvider`

## Membangun & Menguji Secara Lokal

**Prasyarat:** Android Studio / JDK 17+ dan Android SDK (compileSdk 36, minSdk 24).

1. Buka folder proyek di Android Studio atau jalankan Gradle dari terminal.
2. Tidak diperlukan file `.env` ataupun API key eksternal — seluruh korpus kutipan, ornamen, font, dan studio poster bekerja 100% offline.
3. Jalankan pengujian unit/Robolectric:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Bangun APK debug:
   ```bash
   ./gradlew :app:assembleDebug
   ```
5. Untuk build rilis Play Store (AAB), siapkan upload keystore melalui variabel lingkungan `KEYSTORE_PATH`, `STORE_PASSWORD`, dan `KEY_PASSWORD` lalu jalankan `./gradlew :app:bundleRelease`.
