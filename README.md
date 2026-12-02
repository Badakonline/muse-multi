# Muse Multi (Private Repository)

> **Status:** Private internal build — repositori ini bersifat privat untuk pengembangan dan distribusi internal aplikasi **Muse Multi** (`com.museai.container`).

**Muse Multi** adalah aplikasi Android native (Kotlin + Jetpack Compose) yang berfungsi sebagai container multi-akun untuk `https://muse.ai` dengan isolasi sesi penuh per profil menggunakan `androidx.webkit` (`ProfileStore` & `WebViewCompat.setProfile`).

---

## Fitur Utama

- **Isolasi Sesi Multi-Profil (`androidx.webkit`)**: Setiap akun memiliki *cookies*, `localStorage`, dan penyimpanan WebView yang terisolasi melalui `ProfileStore` dan `WebViewCompat.setProfile`, lengkap dengan fitur *Rename*, *Reset Sesi*, dan *Hapus Akun*.
- **3 Halaman Home + Mobile Bottom Navigation (`MobileFloatingNavDock`)**:
  - **Akun (`AccountSwitcherScreen`)**: Daftar profil akun dengan filter status (`Semua`, `Aktif`, `Baru`), indikator *Cookie Tersimpan* & *RAM Aktif*, serta tombol tambah akun (`AddAccountSheet`).
  - **Monitor (`MonitorPage`)**: Ringkasan telemetri lokal (penggunaan heap JVM, RAM perangkat, storage profil, versi WebView, grafik aktivitas 7 hari, dan probe status/latensi `https://muse.ai`).
  - **Sesi (`SessionsPage`)**: Manajemen tab WebView yang masih aktif (*warm*) di RAM beserta daftar profil yang memiliki cookie tersimpan.
- **Workspace WebView (`WebViewWorkspaceScreen`)**: Mendukung file chooser untuk upload, `DownloadManager` untuk unduhan, penanganan tombol *Back*, serta tombol pengalih akun **floating & draggable** yang menyimpan posisi terakhirnya.
- **Sinkronisasi Kuota Token Otomatis (`v1.3.0`)**: Membaca kuota **Weekly** (persentase terpakai & tanggal reset) dan **Additional Tokens** (persentase terpakai, sisa token, status permanen) **secara otomatis tanpa perlu membuka menu General**, melalui Server Action `fetchSubscriptionAction` pada sesi `muse.ai` yang sudah login, plus update pasca-chat dan tampilan di kartu depan & tab **Monitor**.
- **Release Optimization**: Menggunakan R8 minification (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), akselerasi hardware, dan dukungan high refresh rate.

---

## Tech Stack

- **Bahasa**: Kotlin (JVM Target 17)
- **UI**: Jetpack Compose + Material 3 (`compose-bom:2024.10.01`)
- **Multi-Profile Engine**: `androidx.webkit:webkit:1.12.1`
- **Build System**: Gradle Kotlin DSL (`compileSdk = 34`, `minSdk = 26`, `targetSdk = 34`)

---

## Struktur Proyek

```text
app/src/main/
├── AndroidManifest.xml
├── proguard-rules.pro
├── java/com/museai/container/
│   ├── MainActivity.kt              # Entry point, state & lifecycle controller
│   ├── MuseWebViewManager.kt        # Multi-profile WebView pool, cookie & download handler
│   ├── AccountRepository.kt         # Persistensi akun & riwayat aktivitas 7 hari
│   ├── TelemetryCollector.kt        # Pembacaan memori, storage & probe HTTPS muse.ai
│   └── ui/
│       ├── AccountSwitcherScreen.kt # Navigasi 3 tab (Akun/Monitor/Sesi) & daftar akun
│       ├── MonitorPage.kt           # Halaman telemetri & statistik
│       ├── SessionsPage.kt          # Halaman manajemen sesi RAM & cookie
│       ├── AddAccountSheet.kt       # Bottom sheet pembuatan profil baru
│       ├── WebViewWorkspaceScreen.kt# Tampilan WebView + floating account switcher
│       ├── Models.kt                # Data model & enum UI (@Immutable)
│       └── Theme.kt                 # Palet warna & tipografi Neo-Bento
└── res/                             # Ikon adaptif launcher & tema system bar
```

---

## Cara Build Lokal

### Prasyarat
- JDK 17 atau JDK 21
- Android SDK (`platforms;android-34`, `build-tools;34.0.0`)

### 1. Debug Build
```bash
./gradlew assembleDebug
```

### 2. Release Build (Signed + R8)
1. Siapkan Android keystore (`.jks`) dan tempatkan di `keystore/muse-release.jks`.
2. Salin template konfigurasi signing:
   ```bash
   cp keystore.properties.example keystore.properties
   ```
3. Isi `storePassword`, `keyAlias`, dan `keyPassword` pada `keystore.properties` (file ini diabaikan oleh `.gitignore`).
4. Jalankan build release:
   ```bash
   ./gradlew assembleRelease
   ```
   Output APK berada di `app/build/outputs/apk/release/app-release.apk`.

---

## Catatan Keamanan & Distribusi

- Repositori ini bersifat **privat**. File `keystore/`, `keystore.properties`, `local.properties`, dan file `.apk` tidak di-commit ke Git.
- Binary APK siap pasang tersedia melalui halaman **GitHub Releases**.
- `android:usesCleartextTraffic="false"` aktif pada `AndroidManifest.xml` untuk membatasi koneksi hanya ke HTTPS.
