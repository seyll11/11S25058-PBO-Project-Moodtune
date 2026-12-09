# Seirama

**Seirama** (*se-irama*: sejalan dengan irama) adalah aplikasi musik yang menyusun koleksi, playlist, dan rekomendasi **berdasarkan aktivitas** pengguna: belajar, olahraga, perjalanan, memasak, tidur, dan berkumpul. Aplikasi ini berbasis Java **Spring Boot + Spring MVC + Thymeleaf + Spring Data JPA** dengan antarmuka teal laut dan kuning kunyit, akun pengguna nyata, dan dashboard administrator.

> Tagline: *Musik seirama dengan aktivitasmu.*

Seirama **bukan** aplikasi pelacak suasana hati. Pengguna tidak diminta menilai atau mencatat perasaan; musik dikelompokkan menurut apa yang sedang dikerjakan.

## Teknologi

- Java 21 (Spring Boot 3.5.x)
- Spring MVC, Thymeleaf, Spring Security
- Spring Data JPA / Hibernate
- Maven
- H2 (default lokal) atau PostgreSQL / MySQL
- HTML5, CSS3, JavaScript vanilla
- Google Gemini (opsional) untuk AI Studio

## Login dan akun

Login hanya memakai **username** dan **password**. Akun yang bisa masuk adalah akun yang tersimpan di database:

- **Admin bawaan (default, selalu diusahakan tersedia):** username **`admin`**, password **`admin123`**.
- Pengguna biasa **harus daftar** lewat halaman **Daftar** terlebih dahulu.

Nilai admin bisa diubah lewat environment variable `SEIRAMA_ADMIN_USERNAME` dan `SEIRAMA_ADMIN_PASSWORD`, tapi untuk kebutuhan praktis/penilaian biarkan default: **admin / admin123**. Password disimpan dalam bentuk hash (BCrypt), tidak plaintext.

Dengan `SEIRAMA_ADMIN_SYNC_PASSWORD=true` (default di `application.properties`), setiap aplikasi **start/restart**, password akun admin akan **disamakan** dengan nilai konfigurasi (`SEIRAMA_ADMIN_PASSWORD`, default `admin123`). Artinya: meski password admin pernah berubah di database, selama setting ini `true` dan kamu tidak mengubah env, login admin akan kembali **`admin` / `admin123`**. Jangan set `false` kalau ingin password admin selalu kembali ke default saat restart.

**Penting (sering jadi masalah):** setelah kamu **daftar akun user baru**, lalu **restart aplikasi** dan tidak bisa login lagi, penyebab paling umum:
- Aplikasi memakai **H2 file** default (`./data/seirama`). Jika kamu menjalankan app dari **folder yang berbeda**, file database bisa tidak ketemu sehingga seolah data hilang. **Selalu jalankan `mvn spring-boot:run` dari folder root project yang sama** (folder yang berisi `pom.xml`).
- Di hosting gratis (mis. Render free tier) storage bisa **ephemeral**; tanpa PostgreSQL, data bisa hilang saat redeploy/restart. Solusi: pakai **PostgreSQL** dan set `DATABASE_URL` (lihat bagian Database di bawah).

## Menjalankan secara lokal

Prasyarat: **JDK 21+** (disarankan JDK 21 LTS) dan **Maven 3.9+**.

Cara tercepat (memakai H2 file dan admin bawaan `admin/admin123`):

```bash
mvn spring-boot:run
```

Buka `http://localhost:8090`.

Jika ingin mengganti password admin sejak awal:

PowerShell:

```powershell
$env:SEIRAMA_ADMIN_USERNAME = "admin"
$env:SEIRAMA_ADMIN_PASSWORD = "ganti-dengan-password-kuat"
mvn spring-boot:run
```

Command Prompt:

```bat
set SEIRAMA_ADMIN_USERNAME=admin
set SEIRAMA_ADMIN_PASSWORD=ganti-dengan-password-kuat
mvn spring-boot:run
```

Pengguna lain dapat membuat akun sendiri melalui halaman **Daftar**. Setelah masuk, pengguna bisa mengubah profil, mengganti password, dan melihat riwayat pemutaran nyata dari mini-player.

## Fitur

### Pengalaman pengguna
- Beranda editorial dengan sidebar, topbar, hero album, pemilih aktivitas, Recently Played nyata, rekomendasi, dan playlist populer.
- Halaman Discover untuk rilisan baru, artis yang sering diputar, playlist populer, dan rekomendasi sesi berikutnya.
- Halaman Recently Played yang merangkum riwayat pemutaran nyata pengguna.
- Enam kategori aktivitas: **Belajar, Olahraga, Perjalanan, Memasak, Tidur, Berkumpul**.
- Koleksi lagu dengan pencarian, filter genre, catatan aktivitas, serta CRUD lengkap.
- Playlist dengan cover, deskripsi, aktivitas, urutan lagu, tombol Play dan Shuffle, serta aksi tambah/hapus/pindah lagu.
- Jejak aktivitas dengan level energi, catatan, tanggal, dan tautan lagu.
- Insights otomatis: genre, aktivitas, artis teratas, dekade, dan ringkasan koleksi.
- AI Studio untuk rekomendasi lagu, rancangan playlist, tema lagu, dan soundscape ambient.
- Pemutar mini dengan progres, seek, volume, mute, maju/mundur 10 detik, ulangi lagu, mode audio dan video YouTube, serta pemulihan sesi.
- Halaman Dengarkan dengan pratinjau iTunes dan fallback video YouTube.
- Palet teal laut `#0F9B8E` dengan aksen kunyit `#E8A23A`, sidebar gelap, tipografi Fraunces + Plus Jakarta Sans, animasi halus, micro-interaction, serta layout desktop/tablet/mobile.

### Akun dan keamanan
- Registrasi, login, logout, profil, dan ganti password.
- Role `ADMIN` dan `USER`; halaman `/admin/**` hanya untuk admin.
- Password BCrypt, CSRF protection, session hardening, dan validasi input di server.
- Riwayat pemutaran per pengguna disimpan di database dan ditampilkan di beranda, profil, dan dashboard admin.

### Dashboard administrator
- Statistik pengguna, admin aktif, lagu, playlist, jurnal, dan total pemutaran.
- Grafik aktivitas tujuh hari terakhir dari data pemutaran nyata.
- Aktivitas terbaru, pendaftar terbaru, dan playlist terpopuler.
- Manajemen pengguna: cari, tambah, edit, ubah role, aktif/nonaktif, reset password, dan hapus.
- Manajemen musik dan playlist admin yang terhubung ke data yang sama dengan halaman pengguna.

## Database dan penyebab akun tidak bisa login setelah restart

Default lokal memakai **H2 file** di `./data/seirama`, sehingga tidak perlu konfigurasi tambahan. Skema dibuat/diperbarui otomatis (`spring.jpa.hibernate.ddl-auto=update`).

Namun, H2 file **tidak cocok untuk deployment** seperti Render free tier karena penyimpanan container bersifat sementara. Saat aplikasi di-restart/redeploy, file H2 hilang, sehingga akun yang sudah didaftarkan ikut hilang. Admin dibuat ulang oleh bootstrap, tetapi akun pengguna biasa tidak. Itulah penyebab akun hasil registrasi tidak bisa login lagi setelah aplikasi ditutup dan dibuka kembali.

Solusinya: gunakan **PostgreSQL** yang persisten. Set `DATABASE_URL` ke database PostgreSQL. Aplikasi otomatis mengubah format `postgresql://...` (format dashboard Render/Neon) menjadi URL JDBC, jadi kamu cukup menyalin connection string yang diberikan penyedia.

### PostgreSQL (direkomendasikan)

```properties
DATABASE_URL=postgresql://user:password@host:5432/seirama
```

atau langsung format JDBC:

```properties
DATABASE_URL=jdbc:postgresql://host:5432/seirama
DATABASE_USERNAME=user
DATABASE_PASSWORD=password
```

Spring Boot juga mengenali `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, dan `SPRING_DATASOURCE_PASSWORD`.

Catatan penting:

1. Jika sebelumnya kamu memakai H2, akun-akun lama tidak otomatis pindah ke PostgreSQL. Daftarkan ulang akun pengguna setelah pindah database. Akun admin akan dibuat ulang otomatis.
2. Pastikan aplikasi membaca database yang sama setiap kali start. Jangan menjalankan H2 dari folder kerja yang berbeda-beda karena H2 membuat file baru di folder `./data` sesuai lokasi aplikasi dijalankan.
3. Untuk deployment Render: buat PostgreSQL instance, lalu isi `DATABASE_URL` di tab **Environment** service web dengan **Internal Database URL** (atau gunakan blueprint `render.yaml` di repository ini). Data pengguna akan bertahan setelah restart/redeploy.

### MySQL (opsional)

```properties
DATABASE_URL=jdbc:mysql://localhost:3306/seirama?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DATABASE_USERNAME=seirama
DATABASE_PASSWORD=password-database
```

Buat database terlebih dahulu:

```sql
CREATE DATABASE seirama CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## Environment variable

| Variabel | Wajib | Keterangan |
|---|---|---|
| `SEIRAMA_ADMIN_USERNAME` | Tidak (default `admin`) | Username akun admin awal. |
| `SEIRAMA_ADMIN_PASSWORD` | Tidak (default `admin123`) | Password admin, di-hash BCrypt saat bootstrap. Ganti untuk pemakaian nyata. |
| `SEIRAMA_ADMIN_SYNC_PASSWORD` | Tidak (default `true`) | Selaraskan password admin yang sudah ada dengan nilai konfigurasi setiap start. |
| `DATABASE_URL` | Tidak (default H2) | URL JDBC atau connection string `postgresql://` / `mysql://`. |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | Tidak | Kredensial database eksternal (opsional jika sudah ada di URL). |
| `SPRING_DATASOURCE_URL/USERNAME/PASSWORD` | Tidak | Alternatif standar Spring Boot. |
| `DB_POOL_SIZE` | Tidak (default `5`) | Ukuran maksimum connection pool Hikari. |
| `THYMELEAF_CACHE` | Tidak (default `true`) | Set `false` saat development agar perubahan template langsung terlihat. |
| `GEMINI_API_KEY` | Tidak | Mengaktifkan AI Studio. Tanpa key, aplikasi tetap berfungsi dan menampilkan panduan setup. |
| `GEMINI_MODEL` | Tidak | Default `gemini-3.8-flash`; sesuaikan dengan model yang tersedia di AI Studio. |
| `YOUTUBE_API_KEY` | Tidak | Pencarian video YouTube via Data API; tanpa key memakai pencarian publik. |
| `PORT` | Tidak | Port server, default `8090`. |

Contoh file environment tersedia di `.env.example`. Jangan commit password atau API key asli.

## Build dan test

```bash
mvn -B test
mvn -B -DskipTests package
java -jar target/seirama-1.0.0.jar
```

Test integrasi mencakup registrasi, login berbasis database, pembatasan akses admin, profil, ganti password, pencatatan pemutaran, dan render seluruh halaman admin.

## Docker

```bash
docker build -t seirama .
docker run --rm -p 8090:8090 \
  -e SEIRAMA_ADMIN_USERNAME=admin \
  -e SEIRAMA_ADMIN_PASSWORD=admin123 \
  -e DATABASE_URL=postgresql://user:password@host:5432/seirama \
  -e GEMINI_API_KEY=opsional \
  seirama
```

`Dockerfile` menggunakan multi-stage build Maven + JRE dan membatasi memori agar nyaman di paket kecil. `render.yaml` menyediakan contoh deployment Render dengan PostgreSQL yang terhubung otomatis.

## Struktur arsitektur

```text
src/main/java/id/seirama/
  model/                 model domain (UserAccount, Song, Playlist, ActivityJournal, PlayEvent)
  domain/port/           port persistence (repository pattern)
  domain/exception/      exception domain
  usecase/               MusicService, PlayHistoryService, ActivityRecommendationService
  usecase/port/          port AI dan audio
  usecase/dto/           DTO hasil use case
  adapter/persistence/   entity JPA, repository Spring Data, adapter
  service/               AccountService, GeminiService, AudioLookupService, UserDetailsService
  config/                SecurityConfig, AdminBootstrap, LoginAuditListener, bean wiring
  web/                   controller MVC, REST kecil untuk play history
  web/form/              form + validasi
src/main/resources/
  templates/             Thymeleaf (layout, halaman pengguna, admin/)
  static/css/style.css   design system Seirama (teal–kunyit) yang responsif
  static/js/             app.js, mini-player.js, ai-loading.js, soundscape.js
  static/images/         favicon dan cover SVG lokal
```

Pemisahan mengikuti MVC + service layer + repository/port-adapter. Model domain tidak bergantung pada JPA; adapter menerjemahkan entity ke model. Seluruh halaman memakai layout, ikon SVG, dan komponen yang sama.

## Catatan

- File React/Express di root (`server.ts`, `index.html`, `package.json`, dll.) adalah versi lama dan **tidak** dipakai oleh build Maven. Aplikasi yang dijalankan adalah proyek Spring Boot di `src/` dan `pom.xml`.
- Data H2 berada di `data/` dan diabaikan Git. Hapus folder tersebut untuk memulai database bersih.
- Password admin bawaan `admin123` disediakan untuk memudahkan penilaian. Untuk pemakaian nyata, ganti lewat `SEIRAMA_ADMIN_PASSWORD`.
- AI Studio membutuhkan koneksi internet dan `GEMINI_API_KEY`. Fitur inti tidak bergantung pada AI.
