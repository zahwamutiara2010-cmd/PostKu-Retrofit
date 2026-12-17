# PostKu - Secure Session (Tugas Pertemuan 10)

| Komponen | Isi |
|---|---|
| Nama | Zahwa Mutiara |
| NIM | 0102523061 |
| Tema | Post / Artikel (NIM berakhiran 1) |
| Area terlindungi | **Profil / Account** (hanya untuk pengguna yang sudah masuk) |
| Provider autentikasi | **Opsi A: FakeAuthProvider** (simulasi server, tanpa konfigurasi Google Cloud) |
| Mata kuliah | Pemrograman Bergerak - Tugas Pertemuan 10 |
| Repository | https://github.com/zahwamutiara2010-cmd/PostKu-Retrofit |

Project ini adalah **kelanjutan Tugas 8 dan 9** (daftar artikel, search reaktif). Tugas 10 menambahkan
login, session, dan proteksi halaman Profil.

## Fitur
1. Layar masuk (email + password) dengan status Loading, tombol Batal, dan pesan error
2. **Auth gate** di akar aplikasi: `SignedIn` -> MainGraph, selain itu -> AuthGraph
3. Halaman **Profil** hanya bisa dibuka setelah masuk; tombol **Keluar** mengembalikan ke layar masuk
4. Simulasi **deep link** ke Profil saat belum masuk -> ditolak oleh `AuthGuard`
5. Simulasi **401 / sesi berakhir**: refresh token dicoba **satu kali** (tanpa loop); gagal -> kembali SignedOut
6. Simulasi jaringan mati (switch) dengan pesan error dan tombol coba lagi
7. Password tidak disimpan saat rotasi layar; email boleh bertahan

## Arsitektur autentikasi
```
AuthScreen / ProfileScreen  --event-->  AuthViewModel / ProfileViewModel
                                              |
                                        AuthRepository (batas sesi)
                                              |
                                        FakeAuthProvider (simulasi server)

AppRoot:  authState (StateFlow)
            SignedIn  -> MainGraph (daftar, detail, profil)
            lainnya   -> AuthGraph (layar masuk)
```
| Komponen | Tugas |
|---|---|
| `AuthState` | `Loading`, `SignedOut(notice)`, `SignedIn(user)`, `Error(message)` |
| `AuthRepository` | Satu-satunya pemegang session; UI tidak pernah memegang token |
| `AuthViewModel` | Mengekspos `StateFlow` read-only; `signIn`, `cancelSignIn`, `signOut` |
| `AuthGuard` | Aturan akses rute terlindungi (dipakai juga oleh simulasi deep link) |
| `FakeAuthProvider` | Server palsu: memvalidasi input, membuat token acak, mengembalikan 401 |

## Keamanan (security hygiene)
- Tidak ada password, token, atau secret yang ditulis di kode, README, atau Git. Token dibuat acak saat runtime.
- Token **hanya di memori** (tidak ke disk). Konsekuensinya aplikasi selalu mulai dari layar masuk setelah ditutup.
  Untuk produksi, token disimpan di penyimpanan terenkripsi (Android Keystore).
- `Session.toString()` disamarkan (`<redacted>`), dan tidak ada pemanggilan `Log` untuk token.
- UI Profil hanya menampilkan nama, email, dan ID pengguna. Token tidak pernah ditampilkan.
- Saat logout, token dibuang dari memori dan dibatalkan di "server".
- Batas kepercayaan: pemeriksaan akses sebenarnya ada di server (di sini disimulasikan oleh `FakeAuthProvider`).
  Auth gate di aplikasi hanya mengatur tampilan, bukan pengganti validasi server.

## Struktur package
```
com.example.postku
|-- PostApp.kt                     # authRepository (singleton)
|-- MainActivity.kt                # memanggil AppRoot()
|-- data
|   |-- auth
|   |   |-- AuthState.kt
|   |   |-- AuthRepository.kt
|   |   |-- DefaultAuthRepository.kt
|   |   |-- FakeAuthProvider.kt
|   |   `-- Session.kt             # Session (token, disamarkan) + UserProfile
|   |-- PostRepository.kt, model/, remote/   # dari Tugas 8-9
`-- ui
    |-- AppRoot.kt                 # auth gate + AuthGuard + AuthGraph
    |-- AuthViewModels.kt          # AuthViewModel, ProfileViewModel
    |-- AuthScreen.kt, ProfileScreen.kt
    |-- PostNavHost.kt             # MainGraph (daftar, detail, profil)
    `-- PostListScreen.kt, PostDetailScreen.kt, PostViewModels.kt
```

## Cara menjalankan
1. Buka folder project di Android Studio, tunggu Gradle sync.
2. Jalankan di HP atau emulator.
3. Di layar masuk, isi email berformat valid (mis. `nama@contoh.com`) dan password **minimal 6 karakter**.
   Tidak ada akun bawaan; password kurang dari 6 karakter sengaja ditolak untuk menguji error.
4. Unit test: klik kanan folder `app/src/test` -> **Run Tests** (tidak butuh HP).

## Pengujian
| # | Skenario | Cara uji | Hasil yang diharapkan | Unit test | Di perangkat |
|---|---|---|---|---|---|
| 1 | Cold launch tanpa session | Buka aplikasi | Layar masuk | Ada | Belum diuji |
| 2 | Login sukses | Isi email dan password valid | Masuk ke daftar artikel | Ada | Belum diuji |
| 3 | Login gagal / batal | Password pendek, atau tekan Batal | Tetap di layar masuk, tidak crash | Ada | Belum diuji |
| 4 | Rute terlindungi saat SignedOut | Tombol simulasi deep link | Ditolak dengan pesan | Ada | Belum diuji |
| 5 | Sesi berakhir (401) | Profil -> Simulasi 401 -> Muat ulang | Pulih lewat satu refresh | Ada | Belum diuji |
| 5b | Sesi berakhir total | Profil -> Simulasi sesi berakhir -> Muat ulang | Kembali ke layar masuk | Ada | Belum diuji |
| 6 | Logout | Profil -> Keluar | Kembali ke layar masuk, token tidak bisa dipakai | Ada | Belum diuji |
| 7 | Rotasi setelah login | Putar layar di Profil | Status tetap SignedIn | Tidak | Belum diuji |
| 8 | Offline / error | Aktifkan switch jaringan mati | Pesan error dan bisa coba lagi | Ada | Belum diuji |

Catatan: kolom "Unit test" berarti skenario itu dicakup `AuthRepositoryTest`. Kolom "Di perangkat"
diperbarui sesuai kenyataan setelah pengujian dilakukan.

## Deklarasi AI
Lihat `DEKLARASI_AI.md`.
