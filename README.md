# MoodTune

MoodTune adalah platform musik yang menyesuaikan koleksi, playlist, dan rekomendasi dengan suasana hati. Versi ini adalah aplikasi Java **Spring Boot + Spring MVC + Thymeleaf + Spring Data JPA** dengan antarmuka gelap premium yang responsif, akun pengguna nyata, dan dashboard administrator.

## Teknologi

- Java 25 (Spring Boot 3.5.x)
- Spring MVC, Thymeleaf, Spring Security
- Spring Data JPA / Hibernate
- Maven
- H2 (default, langsung jalan) atau MySQL / PostgreSQL
- HTML5, CSS3, JavaScript vanilla
- Google Gemini (opsional) untuk AI Studio

## Menjalankan secara lokal

Prasyarat: **JDK 25+** dan **Maven 3.9+**.

PowerShell:

```powershell
$env:MOODTUNE_ADMIN_USERNAME = "admin"
$env:MOODTUNE_ADMIN_PASSWORD = "ganti-dengan-password-kuat"
mvn spring-boot:run
```

Command Prompt:

```bat
set MOODTUNE_ADMIN_USERNAME=admin
set MOODTUNE_ADMIN_PASSWORD=ganti-dengan-password-kuat
mvn spring-boot:run
```

Buka `http://localhost:8090`.

Akun admin awal dibuat otomatis saat aplikasi pertama kali berjalan. Password **tidak pernah ditulis di source code**; nilainya dibaca dari environment lalu di-hash dengan BCrypt. Jika `MOODTUNE_ADMIN_PASSWORD` kosong, aplikasi sengaja berhenti dengan pesan yang jelas.

Pengguna lain dapat membuat akun sendiri melalui halaman **Daftar**. Setelah masuk, pengguna bisa mengubah profil, mengganti password, dan melihat riwayat pemutaran nyata dari mini-player.

## Fitur

### Pengalaman pengguna
- Beranda premium dengan sidebar kaca, topbar lengket, hero, rekomendasi mood, playlist populer, Recently Played nyata, dan statistik koleksi.
- Enam kategori mood: **Happy, Sad, Relax, Focus, Energetic, Romantic**.
- Koleksi lagu dengan pencarian, filter genre, catatan mood, serta CRUD lengkap.
- Playlist dengan cover, deskripsi, mood, urutan lagu, dan aksi tambah/hapus/pindah lagu.
- Jurnal mood dengan level energi, catatan, tanggal, dan tautan lagu.
- Insights otomatis: genre, mood, artis teratas, dekade, dan ringkasan koleksi.
- AI Studio untuk rekomendasi lagu, rancangan playlist, tema lagu, dan soundscape ambient.
- Pemutar mini dengan progres, seek, volume, mute, maju/mundur 10 detik, mode audio dan video YouTube, serta pemulihan sesi.
- Halaman Dengarkan dengan pratinjau iTunes dan fallback video YouTube.
- Tema gelap, gradien ungu/biru/pink, animasi halus, micro-interaction, dan layout desktop/tablet/mobile.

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

## Database

Default memakai H2 file di `./data/moodtune`, sehingga tidak perlu konfigurasi tambahan. Skema dibuat/diperbarui otomatis (`spring.jpa.hibernate.ddl-auto=update`).

### MySQL (opsional)

```properties
DATABASE_URL=jdbc:mysql://localhost:3306/moodtune?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DATABASE_USERNAME=moodtune
DATABASE_PASSWORD=password-database
```

Buat database terlebih dahulu:

```sql
CREATE DATABASE moodtune CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### PostgreSQL (opsional, mis. Render/Neon)

```properties
DATABASE_URL=jdbc:postgresql://host:5432/moodtune
DATABASE_USERNAME=user
DATABASE_PASSWORD=password
```

Spring Boot juga mengenali `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, dan `SPRING_DATASOURCE_PASSWORD`.

## Environment variable

| Variabel | Wajib | Keterangan |
|---|---|---|
| `MOODTUNE_ADMIN_USERNAME` | Ya (default `admin`) | Username akun admin awal. |
| `MOODTUNE_ADMIN_PASSWORD` | Ya | Password admin awal, di-hash BCrypt saat bootstrap. |
| `DATABASE_URL` | Tidak | URL JDBC MySQL/PostgreSQL; default H2. |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | Tidak | Kredensial database eksternal. |
| `GEMINI_API_KEY` | Tidak | Mengaktifkan AI Studio. Tanpa key, aplikasi tetap berfungsi dan menampilkan panduan setup. |
| `GEMINI_MODEL` | Tidak | Default `gemini-3.8-flash`; sesuaikan dengan model yang tersedia di AI Studio. |
| `YOUTUBE_API_KEY` | Tidak | Pencarian video YouTube via Data API; tanpa key memakai pencarian publik. |
| `PORT` | Tidak | Port server, default `8090`. |

Contoh file environment tersedia di `.env.example`. Jangan commit password atau API key asli.

## Build dan test

```bash
mvn -B test
mvn -B -DskipTests package
java -jar target/moodtune-1.0.0.jar
```

Test integrasi mencakup registrasi, login berbasis database, pembatasan akses admin, profil, ganti password, pencatatan pemutaran, dan render seluruh halaman admin.

## Docker

```bash
docker build -t moodtune .
docker run --rm -p 8090:8090 \
  -e MOODTUNE_ADMIN_USERNAME=admin \
  -e MOODTUNE_ADMIN_PASSWORD=ganti-password \
  -e GEMINI_API_KEY=opsional \
  -v moodtune-data:/app/data \
  moodtune
```

`Dockerfile` menggunakan multi-stage build Maven + JRE dan membatasi memori agar nyaman di paket kecil. `render.yaml` menyediakan contoh deployment Render; isi `MOODTUNE_ADMIN_PASSWORD` dan kredensial database melalui dashboard Render, bukan di repository.

## Struktur arsitektur

```text
src/main/java/id/moodtune/
  model/                 model domain (UserAccount, Song, Playlist, MoodJournal, PlayEvent)
  domain/port/           port persistence (repository pattern)
  domain/exception/      exception domain
  usecase/               MusicService, PlayHistoryService, MoodRecommendationService
  usecase/port/          port AI dan audio
  usecase/dto/           DTO hasil use case
  adapter/persistence/   entity JPA, repository Spring Data, adapter
  service/               AccountService, GeminiService, AudioLookupService, UserDetailsService
  config/                SecurityConfig, AdminBootstrap, LoginAuditListener, bean wiring
  web/                   controller MVC, REST kecil untuk play history
  web/form/              form + validasi
src/main/resources/
  templates/             Thymeleaf (layout, halaman pengguna, admin/)
  static/css/style.css   design system gelap dan responsive
  static/js/             app.js, mini-player.js, ai-loading.js, soundscape.js
  static/images/         favicon dan cover SVG lokal
```

Pemisahan mengikuti MVC + service layer + repository/port-adapter. Model domain tidak bergantung pada JPA; adapter menerjemahkan entity ke model. Seluruh halaman memakai layout, ikon SVG, dan komponen yang sama.

## Catatan

- File React/Express di root (`server.ts`, `index.html`, `package.json`, dll.) adalah versi lama dan **tidak** dipakai oleh build Maven. Aplikasi yang dijalankan adalah proyek Spring Boot di `src/` dan `pom.xml`.
- Data H2 berada di `data/` dan diabaikan Git. Hapus folder tersebut untuk memulai database bersih.
- AI Studio membutuhkan koneksi internet dan `GEMINI_API_KEY`. Fitur inti tidak bergantung pada AI.
