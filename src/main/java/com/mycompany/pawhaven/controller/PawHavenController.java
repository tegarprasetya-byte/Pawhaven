/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.controller;

import com.mycompany.pawhaven.model.Admin;
import com.mycompany.pawhaven.model.Adopter;
import com.mycompany.pawhaven.model.Adoption;
import com.mycompany.pawhaven.model.Animal;
import com.mycompany.pawhaven.model.ArsipKatalog;
import com.mycompany.pawhaven.model.CareRecord;
import com.mycompany.pawhaven.model.DataHewan;
import com.mycompany.pawhaven.model.PawHavenSystem;
import com.mycompany.pawhaven.model.User;
import com.mycompany.pawhaven.model.Validasi;

import java.io.*;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

/** Menerima aksi dari tampilan dan meneruskannya sesuai peran pengguna aktif. */
public final class PawHavenController {

    private final PawHavenSystem sistem;

    private final ArsipKatalog arsip;

    private final Admin admin = new Admin("admin", "admin123", "Administrator PawHaven");

    private final Adopter adopterDemo =
            new Adopter("adopter", "user123", "Pengguna Demo", "081234567890");

    private Adopter adopter;

    private User pengguna;

    private Consumer<String> pindah = peran -> {};

    /**
     * Membuat pengendali dari model dan lokasi arsip.
     * @param sistem model aplikasi
     * @param fileArsip lokasi berkas salinan katalog
     */
    public PawHavenController(PawHavenSystem sistem, Path fileArsip) {
        this.sistem = sistem;
        this.arsip = new ArsipKatalog(fileArsip);
    }

    /**
     * Mendaftarkan callback perpindahan halaman.
     * @param pindah callback yang menerima nama halaman/peran
     */
    public void navigasi(Consumer<String> pindah) {
        this.pindah = pindah;
    }

    /**
     * Memverifikasi kredensial sebelum mengaktifkan sesi.
     * @param peran peran pilihan pengguna
     * @param username nama akun
     * @param password kata sandi
     * @throws IllegalArgumentException jika peran atau kredensial tidak valid
     */
    public void login(String peran, String username, String password) {
        String usernameMasukan = Validasi.wajib(username, "Username");
        User akunTujuan;
        if ("Admin".equals(peran)) {
            akunTujuan = admin;
        } else if ("Adopter".equals(peran)) {
            Adopter terdaftar = sistem.cariAkun(usernameMasukan);
            akunTujuan = terdaftar != null ? terdaftar : adopterDemo;
        } else {
            throw new IllegalArgumentException("Pilih peran pengguna.");
        }
        if (!akunTujuan.login(usernameMasukan, password)) {
            throw new IllegalArgumentException("Username atau password " + peran + " salah.");
        }
        adopter = akunTujuan instanceof Adopter akunAdopter ? akunAdopter : null;
        pengguna = akunTujuan;
        pindah.accept(peran);
    }

    /**
     * Meneruskan registrasi kepada model.
     * @param username nama akun unik
     * @param password kata sandi
     * @param nama nama pengguna
     * @param telepon nomor telepon
     * @throws IllegalArgumentException jika input tidak valid atau akun duplikat
     * @throws UncheckedIOException jika penyimpanan gagal
     */
    public void daftar(String username, String password, String nama, String telepon) {
        sistem.daftarAkun(username, password, nama, telepon);
    }

    /**
     * Menghapus sesi aktif dan kembali ke halaman login.
     */
    public void logout() {
        pengguna = null;
        adopter = null;
        pindah.accept("Login");
    }

    /**
     * Mengambil nama pengguna aktif.
     * @return nama yang ditampilkan
     * @throws IllegalArgumentException jika belum masuk
     */
    public String namaPengguna() {
        if (pengguna == null) {
            throw new IllegalArgumentException("Silakan masuk terlebih dahulu.");
        }
        return pengguna.getNama();
    }

    private void periksa(User peran) {
        if (pengguna == null || pengguna != peran) {
            throw new IllegalArgumentException("Silakan masuk dengan peran yang sesuai.");
        }
    }

    /**
     * Mengambil seluruh katalog untuk admin.
     * @return daftar hewan
     * @throws IllegalArgumentException jika bukan admin
     */
    public List<Animal> hewan() {
        periksa(admin);
        return sistem.getDaftarHewan();
    }

    /**
     * Mengambil seluruh pengajuan untuk admin.
     * @return daftar pengajuan
     * @throws IllegalArgumentException jika bukan admin
     */
    public List<Adoption> pengajuan() {
        periksa(admin);
        return sistem.getDaftarAdopsi();
    }

    /**
     * Mengambil seluruh riwayat perawatan.
     * @return daftar catatan
     * @throws IllegalArgumentException jika bukan admin
     */
    public List<CareRecord> perawatan() {
        periksa(admin);
        return sistem.getDaftarPerawatan();
    }

    /**
     * Menambah hewan melalui parameter individual (kompatibilitas pemanggil lama).
     * @param nama nama hewan
     * @param jenis jenis hewan
     * @param usia usia dalam bulan
     * @param kelamin jenis kelamin
     * @param kesehatan kondisi kesehatan
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public void tambah(String nama, String jenis, int usia, String kelamin, String kesehatan) {
        periksa(admin);
        tambah(new DataHewan(nama, jenis, usia, kelamin, kesehatan));
    }

    /**
     * Menambah hewan melalui objek masukan.
     * @param data masukan hewan
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public void tambah(DataHewan data) {
        periksa(admin);
        sistem.tambahHewan(data);
    }

    /**
     * Mengubah hewan melalui parameter individual.
     * @param hewan hewan terpilih
     * @param nama nama hewan
     * @param jenis jenis hewan
     * @param usia usia dalam bulan
     * @param kelamin jenis kelamin
     * @param kesehatan kondisi kesehatan
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public void ubah(Animal hewan, String nama, String jenis, int usia, String kelamin, String kesehatan) {
        periksa(admin);
        ubah(hewan, new DataHewan(nama, jenis, usia, kelamin, kesehatan));
    }

    /**
     * Mengubah hewan melalui objek masukan.
     * @param hewan hewan terpilih
     * @param data data revisi
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public void ubah(Animal hewan, DataHewan data) {
        periksa(admin);
        if (hewan == null || !sistem.ubahHewan(hewan.getId(), data)) {
            throw new IllegalArgumentException("Hewan tidak ditemukan.");
        }
    }

    /**
     * Memeriksa kendala penghapusan sebelum dialog konfirmasi.
     * @param hewan hewan terpilih
     * @return alasan kendala atau null jika boleh dihapus
     * @throws IllegalArgumentException jika bukan admin
     */
    public String kendalaHapus(Animal hewan) {
        periksa(admin);
        if (hewan == null) {
            throw new IllegalArgumentException("Pilih hewan terlebih dahulu.");
        }
        return sistem.cekKendalaHapusHewan(hewan.getId());
    }

    /**
     * Meneruskan penghapusan hewan.
     * @param hewan hewan terpilih
     * @return true jika berhasil
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public boolean hapus(Animal hewan) {
        periksa(admin);
        if (hewan == null) {
            throw new IllegalArgumentException("Pilih hewan terlebih dahulu.");
        }
        return sistem.hapusHewan(hewan.getId());
    }

    /**
     * Meneruskan keputusan adopsi.
     * @param pengajuan pengajuan terpilih
     * @param keputusan setuju atau tolak
     * @return true jika keputusan tersimpan
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public boolean proses(Adoption pengajuan, String keputusan) {
        periksa(admin);
        if (pengajuan == null) {
            throw new IllegalArgumentException("Pilih pengajuan terlebih dahulu.");
        }
        return sistem.prosesAdopsi(pengajuan.getId(), keputusan);
    }

    /**
     * Meneruskan pencatatan perawatan.
     * @param hewan hewan yang dirawat
     * @param jenis jenis perawatan
     * @param tanggal tanggal dd-MM-yyyy
     * @param keterangan catatan perawatan
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public void catat(Animal hewan, String jenis, String tanggal, String keterangan) {
        periksa(admin);
        sistem.tambahPerawatan(hewan, jenis, tanggal, keterangan);
    }

    /**
     * Menyimpan salinan katalog untuk admin.
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public void simpanArsip() {
        periksa(admin);
        try {
            arsip.simpan(sistem.getDaftarHewan());
        } catch (IOException kejadian) {
            throw new UncheckedIOException(
                    "Gagal menyimpan arsip: " + kejadian.getMessage(), kejadian);
        }
    }

    /**
     * Membaca salinan katalog untuk admin.
     * @return daftar hewan arsip
     * @throws IllegalArgumentException jika bukan admin atau input tidak valid
     * @throws UncheckedIOException jika akses berkas gagal
     */
    public List<Animal> bacaArsip() {
        periksa(admin);
        try {
            return arsip.baca();
        } catch (IOException kejadian) {
            throw new UncheckedIOException(
                    "Gagal membaca arsip: " + kejadian.getMessage(), kejadian);
        }
    }

    /**
     * Meneruskan pencarian katalog adopter.
     * @param kata kata pencarian
     * @return hewan tersedia yang cocok
     * @throws IllegalArgumentException jika bukan adopter atau input tidak valid
     */
    public List<Animal> katalog(String kata) {
        periksa(adopter);
        return sistem.cariKatalog(kata);
    }

    /**
     * Meneruskan pengajuan dari adopter aktif.
     * @param hewan hewan pilihan
     * @param alamat alamat pemohon
     * @param alasan alasan adopsi
     * @return true jika pengajuan tersimpan
     * @throws IllegalArgumentException jika bukan adopter atau input tidak valid
     * @throws UncheckedIOException jika penyimpanan gagal
     */
    public boolean ajukan(Animal hewan, String alamat, String alasan) {
        periksa(adopter);
        return sistem.ajukanAdopsi(hewan, adopter, alamat, alasan);
    }

    /**
     * Mengambil riwayat adopter yang sedang masuk.
     * @return pengajuan milik akun aktif
     * @throws IllegalArgumentException jika bukan adopter atau input tidak valid
     */
    public List<Adoption> statusSaya() {
        periksa(adopter);
        return sistem.riwayatAdopter(adopter.getUsername());
    }
}
