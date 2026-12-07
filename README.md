# PawHaven

Aplikasi desktop Java untuk mengelola adopsi hewan. Admin mengelola katalog, memutuskan pengajuan, dan mencatat perawatan. Adopter mencari hewan, melihat detail, mengirim formulir, dan memantau pengajuannya. GUI JavaFX dan menu terminal memakai data yang sama. ZIP memuat empat hewan dari proyek awal, yaitu Milo, Luna, Bruno, dan Ree.

## Menjalankan dari VS Code atau NetBeans

Ekstrak ZIP lalu buka folder **PawHaven** yang berisi `pom.xml`. Gunakan **JDK 21** dan **Maven 3.9**. Jalankan perintah berikut dari folder tersebut. Saat pertama kali dijalankan, Maven membutuhkan internet untuk mengunduh JavaFX dan JUnit.

| Tujuan | Perintah |
| --- | --- |
| Membuka GUI JavaFX | `mvn javafx:run` |
| Menjalankan seluruh tes JUnit | `mvn clean test` |
| Mengompilasi untuk mode terminal | `mvn compile` |
| Membuka menu terminal setelah kompilasi | `java -cp target/classes com.mycompany.pawhaven.Main` |

| Peran di layar login | Username | Password demo |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Adopter | `adopter` | `user123` |

Adopter baru dapat memilih **Daftar akun adopter** di layar login. Isi nama, username, nomor telepon, dan password. Password diminta dua kali dan minimal enam karakter. Username yang sudah terpakai ditolak. Akun disimpan dalam `data/akun.txt` dan dapat dipakai kembali setelah aplikasi dibuka ulang.

## Penerapan tiap modul

Kedua PDF berlabel Pertemuan 11 membahas topik yang berbeda. Nama kelas di bawah dapat dicari langsung di IDE.

| Pertemuan | Sudah ada dalam ZIP awal | Penerapan dalam revisi |
| --- | --- | --- |
| 10 · Exception handling dan koleksi | `ArrayList` untuk hewan, pengajuan, dan perawatan. Konversi angka dan tanggal menggunakan `try-catch`. | `PawHavenSystem.cariHewanById` memakai `HashMap<Integer, Animal>`. `Validasi` melempar kesalahan untuk isian invalid. `FileHandler.gantiFile` mendeklarasikan `throws IOException` dan menghapus file sementara di `finally`. |
| 11 · Relasi antarobjek | `FormHewan.isi(Animal)` membaca objek untuk mengisi form (asosiasi). `Adoption` menyimpan referensi ke hewan dan pemohon yang sudah ada (agregasi). | Untuk komposisi, setiap `Adoption` membuat dan memiliki satu `DetailPengajuan`. Alamat dan alasan itu tetap milik pengajuan bersangkutan. |
| 11 · File I/O dan serialisasi | `FileHandler` membaca dan menulis TXT. `Animal` sudah mengimplementasikan `Serializable`. ZIP juga memiliki arsip DAT lama. | `ArsipKatalog` melakukan `writeObject` dan `readObject`. Admin dapat menyimpan atau melihat salinan katalog dari tab **Data Hewan**. |
| 12 · JavaFX dasar | Stage, Scene, layout, kontrol, tabel, dan event tombol sudah berfungsi. | Tampilan yang sama dibagi menjadi `LoginView`, `AdminView`, dan `AdopterView`. `PawHavenApp.start` menyiapkan jendela dan navigasi. |
| 13 · Form, validasi, dan dialog | Form hewan, perawatan, dan adopsi sudah memiliki pemeriksaan isian, dialog pesan, serta konfirmasi. | Aturan data diperiksa juga di model. Contohnya, usia nol sah, usia negatif ditolak, dan 29 Februari hanya diterima pada tahun kabisat. Jika penyimpanan gagal, GUI menampilkan kesalahan dan tidak menampilkan pesan berhasil. |
| 14 · MVC | Entitas dan sebagian operasi bisnis sudah ada. Penanganan GUI, pencarian, dan perubahan hewan masih bercampur di `PawHavenApp`. | View mengumpulkan input, controller menangani aksi dan peran, model memeriksa aturan serta menyimpan hasil. Perubahan hewan melalui GUI sekarang tersimpan setelah aplikasi dibuka ulang. |
| 15 · Kualitas kode, debugging, pengujian, dokumentasi | Folder tes kosong. Belum ada README atau dependensi JUnit. | Registrasi dipisah ke AkunAdopter, pencarian dan riwayat dipindah ke model, DataHewan mengelompokkan parameter tambah/ubah, dan proses persetujuan dipecah menjadi method lebih kecil. Status serta panjang minimum password memakai konstanta bernama. Javadoc dilengkapi dan 5 tes AAA ditambahkan (total 21). |

Materi awal yang tercantum di bagian Tugas 4 juga terdapat dalam proyek. `Main` memakai `Scanner`, percabangan, dan perulangan. `User` menyimpan atribut privat dengan getter/setter. `Admin` dan `Adopter` mewarisi `User` dan mengimplementasikan `tampilkanMenu()`.

## Struktur MVC

Kode utama ada di `src/main/java/com/mycompany/pawhaven/`. Kode dikelompokkan ke package `model`, `view`, dan `controller`. Tiga kelas titik masuk tetap berada di package utama. Pembaca arsip mendukung nama kelas Animal dari package lama.

| Tanggung jawab | Kelas | Contoh |
| --- | --- | --- |
| Model | `Animal`, `User`, `Admin`, `Adopter`, `Adoption`, `DetailPengajuan`, `CareRecord`, `PawHavenSystem`, `AkunAdopter`, `DataHewan`, `Validasi` | Menolak pengajuan kedua untuk hewan yang masih memiliki pengajuan menunggu. |
| Penyimpanan model | `FileHandler`, `ArsipKatalog` | Menghubungkan baris pengajuan atau perawatan ke objek hewan melalui ID. |
| View JavaFX | `LoginView`, `AdminView`, `AdopterView`, `FormHewan`, `Tampilan` | Menampilkan tabel, membaca kolom yang diisi pengguna, dan menampilkan dialog. |
| Controller | `PawHavenController` | Menerima aksi **Ubah yang Dipilih**, memeriksa peran admin, lalu memanggil `PawHavenSystem.ubahHewan`. |
| Titik masuk | `PawHavenApp`, `PawHavenLauncher`, `Main` | Menjalankan GUI atau menu terminal. |

## Data dan arsip

Nama hewan pada form tambah dan ubah wajib mengandung minimal satu huruf. Alamat dan alasan pengajuan juga diperiksa masing-masing dengan aturan yang sama. Angka dan tanda baca boleh menyertai huruf. Setelah persetujuan admin, tabel pengajuan dan tabel hewan langsung diperbarui.

- `data/hewan.txt`, `data/adopsi.txt`, dan `data/perawatan.txt` menyimpan data aktif dalam UTF-8. `ArrayList` dan `HashMap` dipakai selama program berjalan.
- Menyetujui adopsi memperbarui pengajuan menjadi **Disetujui** dan hewan menjadi **Diadopsi**. Penolakan membuat hewan dapat diajukan lagi. Hewan dengan riwayat pengajuan atau perawatan dilindungi dari penghapusan.
- **Simpan salinan katalog** menulis daftar objek hewan ke `data/katalog.dat`. **Lihat salinan katalog** membuka tabel arsip untuk dibaca. Sebelum salinan baru dibuat, tombol itu menampilkan katalog lama dari `pawhaven_data.dat`. Arsip berisi katalog hewan saja.
- Berkas tes ada di `src/test/java/com/mycompany/pawhaven/PawHavenTest.java`. Setiap tes memakai folder sementara tersendiri, sehingga tes dapat diulang tanpa mengubah empat hewan bawaan.

## Memverifikasi untuk demo

1. Masuk sebagai admin. Pilih satu hewan, ubah kondisi kesehatan, lalu klik **Ubah yang Dipilih**. Tutup dan buka aplikasi lagi untuk melihat nilai yang tersimpan.
2. Masuk sebagai adopter. Pilih hewan tersedia, isi alamat dan alasan, lalu klik **Ajukan Adopsi**. Buka **Status Pengajuan** untuk melihat status **Menunggu**.
3. Masuk kembali sebagai admin. Buka **Pengajuan Adopsi**, pilih baris tadi, lalu klik **Setujui**. Periksa perubahan status hewan di **Data Hewan**.
4. Untuk mengikuti alur di debugger IDE, pasang breakpoint di `PawHavenController.ubah` dan `PawHavenSystem.prosesAdopsi`. Jalankan `PawHavenLauncher` dalam mode Debug. Pada persetujuan, amati `keputusan`, `adoption.getStatus()`, dan `hewan.getStatusAdopsi()` sambil melangkah melewati penyimpanan.
5. Jalankan `mvn clean test`. Dua puluh satu tes memeriksa akses peran, CRUD, pencarian, isolasi riwayat pengguna, alur persetujuan dan penolakan, tanggal kabisat, serialisasi, file rusak, pemulihan setelah gagal simpan, registrasi, serta validasi huruf pada nama hewan, alamat, dan alasan.

Revisi penulisan kode menggunakan indentasi empat spasi, blok kondisi dengan kurung kurawal, dan nama variabel seperti `hewan`, `pengajuan`, serta `kolom`. Pencarian katalog dan pengajuan pengguna memakai perulangan yang dapat diikuti langkah demi langkah. Pembacaan TXT menyebutkan nama setiap kolom sebelum membuat objek.

Setelah pemisahan package, jalankan `mvn clean test` dan `mvn javafx:run` pada lingkungan dengan Maven dan JavaFX untuk memverifikasi kembali aplikasi.

## Pertemuan 15 — pemeriksaan akhir UAP

Lihat `CODE_REVIEW.md` untuk temuan, perubahan, bukti pengujian alternatif, dan checklist pengujian lokal. Refactoring mempertahankan file TXT dan DAT, akun demo, serta antarmuka JavaFX. `PawHavenSystem` tetap menjadi pintu masuk operasi model; pengelolaan akun kini berada di kelas `AkunAdopter`. Overload lama dipertahankan agar CLI dan pengujian yang sudah ada tetap kompatibel.

Jika `mvn` tidak dikenali di PowerShell, pasang Maven dan tambahkan folder `bin` ke PATH, lalu buka ulang VS Code. Periksa `java -version` dan `mvn -v`. Alternatifnya, gunakan Extension Pack for Java dan Maven for Java, buka folder yang berisi `pom.xml`, tunggu impor dependensi, lalu jalankan `PawHavenLauncher.java` melalui Run Java. Jalankan tes melalui panel Testing. Jangan memasukkan akun pribadi atau password sungguhan ke repo publik; penyimpanan akun TXT versi praktikum ini masih berupa teks biasa.

Untuk membuat dokumentasi HTML Javadoc (Maven diperlukan): `mvn javadoc:javadoc`. Hasil biasanya berada di `target/site/apidocs/` atau `target/reports/apidocs/` sesuai versi plugin.

Sebelum dikumpulkan, jalankan GUI dan seluruh tes JUnit asli di IDE, ambil screenshot keduanya, push source + test + README ke repository publik, dan kirim tautan serta screenshot lewat formulir modul: https://forms.gle/vhEJu1m2k3tFQyEx7. Deadline pada modul: 7 Desember 2026, pukul 23.59.

## Menjalankan di Apache NetBeans

1. Ekstrak ZIP, pilih **File > Open Project**, kemudian pilih folder `PawHaven` yang memiliki `pom.xml`.
2. Gunakan JDK 21 atau lebih baru (proyek dikompilasi dengan release 21). Tunggu Maven menyelesaikan pengunduhan dependensi JavaFX dan JUnit.
3. Klik kanan proyek `Pawhaven` > **Clean and Build** untuk memeriksa kompilasi dan pengujian.
4. Klik kanan proyek > **Run** (F6 untuk proyek utama). `nbactions.xml` mengarahkan aksi Run ke `javafx:run`, bukan CLI `Main.java`.
5. Untuk menjalankan semua tes, klik kanan proyek > **Test** (Alt+F6 untuk proyek utama). Atau buka **Test Packages > com.mycompany.pawhaven > PawHavenTest.java**, klik kanan > **Test File**.
6. Periksa panel **Output** atau **Test Results**. Hasil yang diharapkan: 21 tes, 0 failures, 0 errors, 0 skipped. Ambil screenshot hasil aktual untuk UAP.

Tidak perlu membuat proyek Java baru atau memindahkan class secara manual. `src/main/java` sudah menggunakan package MVC dan `src/test/java` sudah berisi tes JUnit 5. Jika ada data pengguna dari proyek lokal sebelumnya, salin data TXT ke folder `data` setelah mencadangkan kedua folder data. ZIP source-only yang diperbaiki tidak menyertakan data lokal terbaru.
