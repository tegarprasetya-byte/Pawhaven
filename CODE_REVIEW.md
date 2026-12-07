# Catatan Code Review — Pertemuan 15

Basis: PawHaven_MVC_Fix.zip. Tujuan: refactoring tanpa mengubah fitur, tampilan, atau format data.

| Temuan | Tindakan |
|---|---|
| Registrasi berada di kelas sistem besar | Extract Class: AkunAdopter mengelola daftar akun, aturan registrasi, dan penyimpanan. |
| Controller menyaring sendiri katalog dan riwayat | Move Method: pindahkan ke model; controller menjaga sesi dan hak akses. |
| Banyak parameter tambah/ubah | Parameter Object: DataHewan (record), digunakan oleh form dan operasi model; overload lama tetap untuk kompatibilitas. |
| Persetujuan mencampur interpretasi keputusan, penulisan, dan pemulihan | Extract Method: statusKeputusan, simpanKeputusan, pulihkanBerkasHewan. |
| Nilai minimum password berupa literal | Konstanta PANJANG_PASSWORD_MINIMAL. |
| Variabel akun bernama hewan pada FileHandler | Rename Variable menjadi akun. |
| Sesi kosong dan pilihan null dapat memicu NullPointerException | Validasi eksplisit di controller dan pembersihan referensi sesi saat logout. |
| Pembuatan pilihan hewan bercampur dengan layout perawatan | Extract Method: siapkanPilihanHewanPerawatan. |
| Dokumentasi publik belum lengkap | Tambahkan Javadoc dengan tag parameter, return, dan exception yang relevan; lengkapi README. |

## Pengujian

- Kompilasi model, controller, CLI dengan javac JDK 21: berhasil.
- 21 skenario dalam PawHavenTest.java lulus pada runner refleksi lokal dengan assertion kompatibel dasar. Ini bukan eksekusi resmi JUnit 5/Surefire.
- Debugger JDK (`jdb`): breakpoint pada `PawHavenSystem.prosesAdopsi` dijalankan dengan ID 1 dan keputusan `setuju`. Setelah dilanjutkan, output `Disetujui / Diadopsi`.
- Pemeriksaan Javadoc bagian non-GUI menggunakan javadoc JDK.
- GUI/JavaFX dan Maven/JUnit asli belum diuji karena dependensi tersebut tidak tersedia di lingkungan pemeriksaan. Tidak ada klaim bahwa seluruh alur GUI telah diperiksa dengan debugger.

## Checklist lokal (wajib sebelum pengumpulan)

- [ ] `mvn clean test`: 21 tes lulus menggunakan JUnit asli.
- [ ] `mvn javafx:run` atau Run Java: GUI terbuka.
- [ ] Uji login tiap role, registrasi, tambah/ubah/hapus, validasi huruf, pengajuan, keputusan, perawatan, arsip, dan restart.
- [ ] Debug dengan breakpoint controller `ubah` / `proses` dan model `simpanKeputusan`, amati input dan status; Step Into, Step Over, Variables/Watch.
- [ ] Ambil screenshot GUI dan hasil pengujian di IDE.
- [ ] Push ke repo publik dan submit form sesuai modul.

## Batasan dan tindak lanjut

Ini adalah pemeriksaan internal oleh pembantu kode, bukan review oleh rekan kelompok. Tidak menjamin bebas seluruh code smell: sejumlah method layout JavaFX dan alur terminal masih relatif panjang. Pemisahan lanjutan dapat dilakukan setelah pengujian GUI penuh agar desain tidak rusak. Password TXT dan kredensial demo tetap mengikuti format praktikum lama; jangan gunakan data sungguhan. Tidak dilakukan push GitHub atau submit form.
