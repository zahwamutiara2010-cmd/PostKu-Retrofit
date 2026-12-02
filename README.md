# PostKu — Remote Data Challenge (REST API + Retrofit)

| Komponen | Isi |
|---|---|
| Nama | Zahwa Mutiara |
| NIM | 0102523061 |
| Tema | Post / Artikel (NIM berakhiran 1) |
| Mata kuliah | Pemrograman Bergerak — Tugas Pertemuan 8 |

## Deskripsi
PostKu menampilkan daftar artikel (post) dari REST API publik JSONPlaceholder, lengkap dengan layar
detail per artikel. Aplikasi menangani kondisi Loading, Success, Empty, dan Error, serta menyediakan
tombol Retry.

## Endpoint yang digunakan
Base URL: `https://jsonplaceholder.typicode.com/`

| Method | Endpoint | Fungsi |
|---|---|---|
| GET | `/posts` | Daftar 100 artikel (layar Daftar) |
| GET | `/posts/{id}` | Satu artikel berdasarkan ID (layar Detail) |

Tidak memakai API key, token, atau data sensitif.

## Fitur
1. Daftar artikel (100 item) dengan LazyColumn
2. Detail artikel berdasarkan ID (request terpisah ke `/posts/{id}`)
3. UI State: Loading, Success, Empty, Error
4. Tombol Retry untuk memuat ulang
5. Pesan error berbeda untuk tanpa internet dan endpoint salah
6. Aplikasi tidak crash saat jaringan gagal

## Arsitektur
```
Compose UI  ->  ViewModel (UiState)  ->  Repository  ->  Retrofit (PostApiService)  ->  JSONPlaceholder
```
Composable tidak memanggil Retrofit. ViewModel hanya bicara ke Repository. Repository yang
memanggil Retrofit, memetakan DTO ke model UI, dan menerjemahkan error jaringan menjadi pesan.

## Struktur package
```
com.example.postku
├── PostApp.kt                  # membuat Repository satu kali
├── MainActivity.kt
├── data
│   ├── PostRepository.kt       # akses data + penanganan error
│   ├── model/Post.kt           # model UI + mapper DTO -> Post
│   └── remote
│       ├── PostDto.kt          # bentuk JSON
│       ├── PostApiService.kt   # definisi endpoint Retrofit
│       └── RetrofitClient.kt   # konfigurasi Retrofit
└── ui
    ├── PostViewModels.kt       # UiState + ViewModel Daftar dan Detail
    ├── PostNavHost.kt          # navigasi list -> detail/{id}
    ├── PostListScreen.kt
    └── PostDetailScreen.kt
```

## Cara menjalankan
1. Buka folder project di Android Studio, tunggu Gradle sync selesai.
2. Sambungkan HP (USB debugging) atau pilih emulator, lalu tekan Run.
3. Perangkat harus terhubung internet untuk memuat data.

## Pengujian
Status: aplikasi berhasil di-build (Gradle build finished). Pengujian di perangkat belum
dapat dilakukan karena emulator crash dan HP tidak terdeteksi oleh Android Studio.

Skenario yang dirancang dan cara mengujinya:
| Skenario | Cara uji | Hasil yang diharapkan | Status |
|---|---|---|---|
| Normal | Buka aplikasi dengan internet | 100 artikel tampil | Belum diuji di perangkat |
| Offline | Matikan Wi-Fi dan data seluler, buka aplikasi | Pesan error dan tombol Coba lagi | Belum diuji di perangkat |
| Endpoint salah | Ubah `@GET("posts")` menjadi `@GET("postsx")` | Pesan error kode 404 | Belum diuji di perangkat |
| Retry | Nyalakan internet, tekan Coba lagi | Data termuat | Belum diuji di perangkat |

Penanganan error ada di `PostRepository.safeCall`: `IOException` (tanpa internet) dan
`HttpException` (endpoint salah) diubah menjadi pesan yang ditampilkan lewat UiState.Error.

## Deklarasi AI
Lihat `DEKLARASI_AI.md`.
