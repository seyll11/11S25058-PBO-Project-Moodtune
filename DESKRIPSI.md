# Deskripsi Proyek — Seirama (Moodtune)

## Ringkasan
**Seirama** (*se-irama*: sejalan dengan irama) adalah aplikasi web musik berbasis **Java Spring Boot** yang membantu pengguna mengelola koleksi lagu, playlist, dan melihat rekomendasi/aktivitas musik sesuai konteks (belajar, olahraga, perjalanan, memasak, tidur, berkumpul). Aplikasi menggunakan **Spring MVC + Thymeleaf + Spring Data JPA + Spring Security**, dengan database **H2** (lokal default) atau **PostgreSQL/MySQL** untuk produksi.

> Tagline: *Musik seirama dengan aktivitasmu.*

---

## Tujuan & Ruang Lingkup (PBO)
Proyek ini mendemonstrasikan penerapan konsep **Pemrograman Berorientasi Objek** dan arsitektur berlapis:
- **Model/Domain** terpisah dari persistence (JPA entity di adapter, model domain di package `model`/`domain`).
- **Service layer / Use case** untuk logika bisnis (mis. `MusicService`, `PlayHistoryService`, `AccountService`).
- **Repository pattern / ports & adapters** (contoh: `domain.port.*`, adapter JPA di `adapter.persistence`).
- **Controller MVC** (`web`), form + validasi, serta keamanan dengan **Spring Security** (role `ADMIN`, `USER`).

---

## Teknologi
- **Java 21 (LTS)**, Spring Boot 3.5.x
- Spring Web (MVC), Thymeleaf, Spring Security
- Spring Data JPA / Hibernate
- Database: H2 (file, default lokal), PostgreSQL / MySQL (opsional)
- Build: Maven
- Frontend template: Thymeleaf + CSS/JS statis
- Opsional: Google Gemini API (AI Studio), YouTube Data API

---

## Fitur Utama

### Pengguna
- Registrasi, login (username + password), logout, profil, ganti password.
- Koleksi lagu: tambah, ubah, hapus, cari/filter (sesuai implementasi UI).
- Playlist: buat/edit/hapus, kelola lagu dalam playlist.
- Riwayat pemutaran dan halaman terkait (Discover/Recent/Insights) sesuai modul yang tersedia.
- Halaman AI/Audio/Theme sesuai fitur di aplikasi (jika dikonfigurasi API key).

### Admin
- Akses area `/admin/**` untuk role `ADMIN`.
- Dashboard dan manajemen pengguna/musik/playlist (sesuai controller admin di proyek).

---

## Akun & Keamanan (catatan penting)
- Password disimpan sebagai **hash BCrypt** (tidak plaintext).
- Admin bawaan (default): **username** `admin`, **password** `admin123`. Dengan `SEIRAMA_ADMIN_SYNC_PASSWORD=true` (default), setiap restart password admin dikembalikan ke konfigurasi → praktis selalu **admin / admin123** untuk demo/penilaian (jangan set ke `false` kalau ingin tetap default).
- Jika **setelah daftar akun user lalu restart aplikasi akun/user hilang dan tidak bisa login**, itu biasanya karena **H2 file** (`./data/seirama`) tidak ditemukan (jalan dari folder berbeda) atau di hosting storage non-persisten. Jalankan `mvn spring-boot:run` dari folder project yang sama, atau gunakan **PostgreSQL** untuk data permanen.

---

## Cara Menjalankan (Lokal)

### Prasyarat
- **JDK 21+** (disarankan JDK 21 LTS)
- **Maven 3.9+**

### Perintah
```bash
mvn spring-boot:run
```
Buka: `http://localhost:8090`

Login demo admin: `admin` / `admin123` (kecuali diubah via environment).

### Build & Test
```bash
mvn -B test
mvn -B -DskipTests package
java -jar target/seirama-1.0.0.jar
```

---

## Database
- **Default (lokal):** H2 file di `./data/seirama` (otomatis dibuat). Skema diurus JPA (`ddl-auto=update`).
- **Deployment/agar data pengguna tidak hilang saat restart:** gunakan **PostgreSQL** (disarankan). Atur `DATABASE_URL` (mendukung format `postgresql://...` yang kemudian dikonversi oleh aplikasi).
- Detail lengkap ada di `README.md`.

---

## Struktur Direktori (singkat)
```
src/main/java/id/seirama/
  model/                # model domain
  domain/port/          # port/repository abstraction
  adapter/persistence/  # JPA entities, repositories, adapters
  usecase/              # logika use case
  service/              # service aplikasi (akun, AI, dll.)
  config/               # security, bootstrap admin, config
  web/                  # controller MVC
src/main/resources/
  templates/            # Thymeleaf
  static/               # CSS/JS/gambar
  application.properties
```

---

## Catatan Deployment
- Tersedia `Dockerfile` (multi-stage Maven + JRE) dan contoh `render.yaml` untuk deployment di Render dengan PostgreSQL.
- Aplikasi membaca port dari environment `PORT` (default 8090).

---

## Catatan Penting
- Folder/file frontend lama (mis. `server.ts`, konfigurasi Vite/React di root) **tidak** digunakan oleh build Maven; aplikasi yang dinilai adalah **Spring Boot** dari `pom.xml` dan `src/`.

---

## Kontak / Identitas Tugas
- Mata kuliah/proyek: **PBO 2026** (sesuai konteks tugas)
- Nama aplikasi: **Seirama (Moodtune)**
