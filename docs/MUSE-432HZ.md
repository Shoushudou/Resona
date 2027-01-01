# Brief untuk Muse — fitur 432 Hz tuning di Resona

Copy-paste seluruh isi file ini ke Muse. Isinya sudah disesuaikan dengan kode Resona
yang sekarang (fork, package `com.shoushudou.resona`, commit awal `a562f21`).

---

## Tugas

Tambahkan fitur **432 Hz tuning** ke Resona (Android music player, Kotlin, Jetpack Compose,
Media3). Fitur ini menurunkan pitch lagu dari referensi A=440 Hz ke A=432 Hz.

Rasio: `432 / 440 = 0.9818181818` → sekitar **−31.77 cents**.

## Repo & lingkungan

- Repo: `https://github.com/Shoushudou/Resona` (branch `main`)
- Package: `com.shoushudou.resona`
- Build: Gradle 9.9.4, AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00,
  Media3 1.10.1, compileSdk 37.1, minSdk 30, JDK 21
- NDK 27.2.12479018, CMake 3.22.1 (dipakai untuk DSP C++ `app/src/main/cpp/equalizer_neon.cpp`)
- Jangan ubah package name, applicationId, atau nama resource yang sudah ada.
- Jangan tambah dependency baru kalau tidak perlu. Kalau perlu, tanya dulu.

## Perilaku yang diminta

### Dua mode

1. **Pitch mode (tempo dipertahankan)**
   - Pitch turun ke A=432, tempo lagu tetap.
   - Pakai time-stretch Media3 (`PlaybackParameters(pitch, speed)`), atau
     processor sendiri kalau Media3 tidak bisa.
   - `pitch = 0.98181818f`, `speed = 1.0f`.

2. **Resample mode (pitch + tempo ikut turun)**
   - Pitch dan tempo turun bersama, seperti tape speed.
   - `pitch = 0.98181818f`, `speed = 0.98181818f`.

### UI

- Toggle 432 Hz di Settings → Playback (dekat Playback speed), plus pilihan mode
  Pitch / Resample.
- Tampilkan status aktif: rasio dan cents, misalnya "A=432 Hz · −31.77 cents".
- Kalau bit-perfect aktif, 432 Hz **tidak bisa** diaktifkan (karena mengubah sinyal).
  Tampilkan alasan yang jelas, jangan silent.

## Titik integrasi yang sudah ada di kode

- Speed/pitch: `MusicService.applyPlaybackSpeed()` (sekitar baris 2120) memakai
  `engine.onPlaybackParametersRequested(...)` lalu `player.setPlaybackSpeed(...)`.
- Preferensi speed: `UserPreferencesRepository` — `PLAYBACK_SPEED` key,
  `playbackSpeedFlow`, `setPlaybackSpeed()`.
- DSP chain: `EqualizerDsp` (double precision, `BAND_COUNT = 10`) dan
  `EqualizerAudioSink`. Kalau 432 Hz butuh processing PCM, taruh di sini.
- Output mode: `AudioOutputMode` — `BIT_PERFECT_USB`, `PCM_FLOAT`, `DIRECT`.
  Catatan penting: **float output (`PCM_FLOAT`) melewati time-stretch** —
  lihat `effectiveAudioOutputModeFor()` di `DualPlayerEngine.kt` (baris ~426).
  Kalau 432 Hz aktif, pastikan output turun ke path yang mendukung time-stretch
  (`SYSTEM_DEFAULT`), jangan biarkan perubahan speed/pitch hilang diam-diam.
- Bit-perfect USB: `BitPerfectUsbAudioOutputProvider` — 432 Hz harus di-bypass
  (atau di-block) karena bit-perfect artinya sampel tidak diubah.

## Kualitas & keamanan

- Jangan mengubah sinyal saat 432 Hz mati (bypass total, tidak boleh ada glitch).
- Jangan mengubah library metadata, backup, atau database.
- Kalau mode 432 Hz tidak didukung di path audio tertentu, tampilkan status
  "Unavailable" + alasan, jangan pura-pura aktif.
- Perhatikan `PlaybackParameters.pitch` hanya berlaku kalau time-stretch aktif.
- Nilai rasio harus dihitung dari konstanta `432.0 / 440.0`, jangan hardcode float.

## Tes

- Unit test untuk: rasio 432/440, cents (−31.77), kedua mode, clamping, dan
  interaksi dengan bit-perfect (harus ditolak).
- Pastikan `./gradlew :app:testDebugUnitTest` lulus.
- Pastikan `./gradlew :app:assembleRelease -Presona.enableAbiSplits=true -Presona.disableReleaseSigning=true` lulus.

## Batasan

- Jangan menyentuh nama/branding. Jangan sebut nama aplikasi lain di kode atau komentar.
- Jangan force-push, jangan rewrite history.
- Kerjakan di branch baru, buat PR ke `main`.
- Tulis commit message yang jelas dalam bahasa Inggris.

## Hasil yang diharapkan

- Fitur 432 Hz jalan di dua mode, bisa di-toggle dari Settings.
- Ada unit test.
- Ada screenshot/deskripsi singkat di PR: cara tes manual di perangkat.
