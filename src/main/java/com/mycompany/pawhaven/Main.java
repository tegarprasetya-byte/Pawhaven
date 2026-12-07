/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

import com.mycompany.pawhaven.model.Admin;
import com.mycompany.pawhaven.model.Adopter;
import com.mycompany.pawhaven.model.Adoption;
import com.mycompany.pawhaven.model.Animal;
import com.mycompany.pawhaven.model.CareRecord;
import com.mycompany.pawhaven.model.PawHavenSystem;
import com.mycompany.pawhaven.model.Validasi;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Antarmuka terminal PawHaven dengan masukan Scanner. */
public class Main {

    private Main() {}

    private static final Scanner input = new Scanner(System.in);

    private static PawHavenSystem sistem;

    private static final Admin adminDemo = new Admin("admin", "admin123", "Administrator PawHaven");

    private static final Adopter adopterDemo =
            new Adopter("adopter", "user123", "Pengguna Demo", "081234567890");

    /**
     * Menjalankan aplikasi.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        try {
            sistem = new PawHavenSystem();
            jalankanMenu();
        } catch (java.io.UncheckedIOException kejadian) {
            System.err.println(kejadian.getMessage());
        } catch (java.util.NoSuchElementException kejadian) {
            System.out.println("Input selesai.");
        }
    }

    private static void jalankanMenu() {
        System.out.println("==========================================");
        System.out.println("       PAWHAVEN - SMART LIVING");
        System.out.println(" Aplikasi Pengelolaan Adopsi Hewan Terlantar");
        System.out.println("==========================================");
        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n========== MENU UTAMA ==========");
            System.out.println("1. Login Admin");
            System.out.println("2. Login Adopter");
            System.out.println("3. Keluar");
            int pilihan = bacaInt("Pilih menu: ");
            switch (pilihan) {
                case 1:
                    loginAdmin();
                    break;
                case 2:
                    loginAdopter();
                    break;
                case 3:
                    berjalan = false;
                    System.out.println("Terima kasih telah menggunakan PawHaven.");
                    break;
                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private static void loginAdmin() {
        System.out.println("\n--- LOGIN ADMIN ---");
        String username = bacaTeks("Username: ");
        String password = bacaTeks("Password: ");
        if (adminDemo.login(username, password)) {
            System.out.println("Login berhasil. Selamat datang, " + adminDemo.getNama() + "!");
            menuAdmin(adminDemo);
        } else {
            System.out.println("Username atau password Admin salah.");
        }
    }

    private static void loginAdopter() {
        System.out.println("\n--- LOGIN ADOPTER ---");
        String username = bacaTeks("Username: ");
        String password = bacaTeks("Password: ");
        if (adopterDemo.login(username, password)) {
            System.out.println("Login berhasil. Selamat datang, " + adopterDemo.getNama() + "!");
            menuAdopter(adopterDemo);
        } else {
            System.out.println("Username atau password Adopter salah.");
        }
    }

    private static void menuAdmin(Admin admin) {
        boolean aktif = true;
        while (aktif) {
            // Polymorphism melalui overriding
            admin.tampilkanMenu();
            int pilihan = bacaInt("");
            switch (pilihan) {
                case 1:
                    tambahDataHewan();
                    break;
                case 2:
                    tampilkanSemuaHewan();
                    break;
                case 3:
                    ubahDataHewan();
                    break;
                case 4:
                    hapusDataHewan();
                    break;
                case 5:
                    tampilkanSemuaPengajuan();
                    break;
                case 6:
                    prosesPengajuan();
                    break;
                case 7:
                    tambahCatatanPerawatan();
                    break;
                case 8:
                    tampilkanRiwayatPerawatan();
                    break;
                case 9:
                    aktif = false;
                    System.out.println("Logout Admin berhasil.");
                    break;
                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private static void menuAdopter(Adopter adopter) {
        boolean aktif = true;
        while (aktif) {
            // Polymorphism melalui overriding
            adopter.tampilkanMenu();
            int pilihan = bacaInt("");
            switch (pilihan) {
                case 1:
                    tampilkanKatalog();
                    break;
                case 2:
                    cariHewan();
                    break;
                case 3:
                    lihatDetailHewan();
                    break;
                case 4:
                    ajukanAdopsi(adopter);
                    break;
                case 5:
                    tampilkanStatusAdopsi(adopter);
                    break;
                case 6:
                    aktif = false;
                    System.out.println("Logout Adopter berhasil.");
                    break;
                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    // ==================== FITUR ADMIN: HEWAN ====================
    private static void tambahDataHewan() {
        System.out.println("\n--- TAMBAH DATA HEWAN ---");
        String nama = bacaTeksBerhuruf("Nama hewan: ", false);
        String jenis = bacaTeksWajib("Jenis hewan (Kucing/Anjing/dll): ");
        int usia = bacaIntPositif("Usia (bulan): ");
        String kelamin = bacaTeksWajib("Jenis kelamin: ");
        String kesehatan = bacaTeksWajib("Kondisi kesehatan: ");
        Animal animal = sistem.tambahHewan(nama, jenis, usia, kelamin, kesehatan);
        System.out.println("Data hewan berhasil ditambahkan. ID: " + animal.getId());
    }

    private static void tampilkanSemuaHewan() {
        System.out.println("\n--- SELURUH DATA HEWAN ---");
        if (sistem.getDaftarHewan().isEmpty()) {
            System.out.println("Belum ada data hewan.");
            return;
        }
        for (Animal animal : sistem.getDaftarHewan()) {
            animal.tampilkanDetail();
        }
    }

    private static void ubahDataHewan() {
        tampilkanSemuaHewan();
        int id = bacaInt("Masukkan ID hewan yang akan diubah: ");
        Animal animal = sistem.cariHewanById(id);
        if (animal == null) {
            System.out.println("Hewan tidak ditemukan.");
            return;
        }
        System.out.println("Kosongkan input jika data tidak ingin diubah.");
        String nama = bacaTeksBerhuruf("Nama baru [" + animal.getNama() + "]: ", true);
        String jenis = bacaTeks("Jenis baru [" + animal.getJenis() + "]: ");
        String usia = bacaTeks("Usia baru [" + animal.getUsia() + "]: ");
        String kelamin = bacaTeks("Jenis kelamin baru [" + animal.getJenisKelamin() + "]: ");
        String kesehatan = bacaTeks("Kesehatan baru [" + animal.getKondisiKesehatan() + "]: ");
        String namaBaru = nama.isEmpty() ? animal.getNama() : nama;
        String jenisBaru = jenis.isEmpty() ? animal.getJenis() : jenis;
        int usiaBaru = animal.getUsia();
        if (!usia.isEmpty()) {
            try {
                int nilaiUsia = Integer.parseInt(usia);
                if (nilaiUsia >= 0) {
                    usiaBaru = nilaiUsia;
                } else {
                    System.out.println("Usia tidak boleh negatif. Usia lama dipertahankan.");
                }
            } catch (NumberFormatException kejadian) {
                System.out.println("Usia tidak valid. Usia lama dipertahankan.");
            }
        }
        String kelaminBaru = kelamin.isEmpty() ? animal.getJenisKelamin() : kelamin;
        String kesehatanBaru = kesehatan.isEmpty() ? animal.getKondisiKesehatan() : kesehatan;
        if (sistem.ubahHewan(id, namaBaru, jenisBaru, usiaBaru, kelaminBaru, kesehatanBaru)) {
            System.out.println("Data hewan berhasil diperbarui.");
        } else {
            System.out.println("Gagal memperbarui data hewan.");
        }
    }

    private static void hapusDataHewan() {
        tampilkanSemuaHewan();
        int id = bacaInt("Masukkan ID hewan yang akan dihapus: ");
        String kendala = sistem.cekKendalaHapusHewan(id);
        if (kendala != null) {
            System.out.println(kendala);
            return;
        }
        if (sistem.hapusHewan(id)) {
            System.out.println("Data hewan berhasil dihapus.");
        } else {
            System.out.println("Data hewan gagal dihapus.");
        }
    }

    // ==================== FITUR ADMIN: ADOPSI ====================
    private static void tampilkanSemuaPengajuan() {
        System.out.println("\n--- DAFTAR PENGAJUAN ADOPSI ---");
        if (sistem.getDaftarAdopsi().isEmpty()) {
            System.out.println("Belum ada pengajuan adopsi.");
            return;
        }
        for (Adoption adoption : sistem.getDaftarAdopsi()) {
            adoption.tampilkanData();
        }
    }

    private static void prosesPengajuan() {
        tampilkanSemuaPengajuan();
        if (sistem.getDaftarAdopsi().isEmpty()) {
            return;
        }
        int id = bacaInt("Masukkan ID pengajuan: ");
        Adoption adoption = sistem.cariAdopsiById(id);
        if (adoption == null) {
            System.out.println("Pengajuan tidak ditemukan.");
            return;
        }
        if (!adoption.getStatus().equals(Adoption.MENUNGGU)) {
            System.out.println("Pengajuan ini sudah diproses.");
            return;
        }
        System.out.println("1. Setujui");
        System.out.println("2. Tolak");
        int keputusan = bacaInt("Pilih keputusan: ");
        boolean berhasil = false;
        if (keputusan == 1) {
            berhasil = sistem.prosesAdopsi(id, "setuju");
        } else if (keputusan == 2) {
            berhasil = sistem.prosesAdopsi(id, "tolak");
        } else {
            System.out.println("Pilihan tidak tersedia.");
            return;
        }
        if (berhasil) {
            System.out.println("Pengajuan berhasil diproses. Status: " + adoption.getStatus());
        } else {
            System.out.println("Pengajuan gagal diproses.");
        }
    }

    // ==================== FITUR ADMIN: PERAWATAN ====================
    private static void tambahCatatanPerawatan() {
        tampilkanSemuaHewan();
        int id = bacaInt("Masukkan ID hewan yang dirawat: ");
        Animal animal = sistem.cariHewanById(id);
        if (animal == null) {
            System.out.println("Hewan tidak ditemukan.");
            return;
        }
        System.out.println("Jenis perawatan:");
        System.out.println("1. Pemberian makan");
        System.out.println("2. Vaksinasi");
        System.out.println("3. Pemberian obat");
        System.out.println("4. Pemeriksaan kesehatan");
        int pilihan = bacaInt("Pilih jenis perawatan: ");
        String jenis;
        switch (pilihan) {
            case 1:
                jenis = "Pemberian makan";
                break;
            case 2:
                jenis = "Vaksinasi";
                break;
            case 3:
                jenis = "Pemberian obat";
                break;
            case 4:
                jenis = "Pemeriksaan kesehatan";
                break;
            default:
                System.out.println("Jenis perawatan tidak tersedia.");
                return;
        }
        String tanggal = bacaTanggal("Tanggal (dd-MM-yyyy, contoh 18-11-2026): ");
        String keterangan = bacaTeksWajib("Keterangan perawatan: ");
        CareRecord record = sistem.tambahPerawatan(animal, jenis, tanggal, keterangan);
        System.out.println("Catatan perawatan berhasil disimpan. ID: " + record.getId());
    }

    private static void tampilkanRiwayatPerawatan() {
        System.out.println("\n--- RIWAYAT PERAWATAN ---");
        if (!sistem.adaRiwayatPerawatan()) {
            System.out.println("Belum ada catatan perawatan.");
            return;
        }
        for (CareRecord record : sistem.getDaftarPerawatan()) {
            record.tampilkanData();
        }
    }

    // ==================== FITUR ADOPTER ====================
    private static void tampilkanKatalog() {
        System.out.println("\n--- KATALOG HEWAN TERSEDIA ---");
        boolean ditemukan = false;
        for (Animal animal : sistem.getDaftarHewan()) {
            if (animal.getStatusAdopsi().equals(Animal.TERSEDIA)) {
                animal.tampilkanDetail();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            System.out.println("Belum ada hewan yang tersedia.");
        }
    }

    private static void cariHewan() {
        String kataKunci = bacaTeks("Masukkan nama hewan: ").toLowerCase();
        boolean ditemukan = false;
        for (Animal animal : sistem.getDaftarHewan()) {
            if (animal.getStatusAdopsi().equals(Animal.TERSEDIA)
                    && animal.getNama().toLowerCase().contains(kataKunci)) {
                animal.tampilkanDetail();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            System.out.println("Hewan tidak ditemukan atau tidak tersedia.");
        }
    }

    private static void lihatDetailHewan() {
        tampilkanKatalog();
        int id = bacaInt("Masukkan ID hewan: ");
        Animal animal = sistem.cariHewanById(id);
        if (animal == null || !animal.getStatusAdopsi().equals(Animal.TERSEDIA)) {
            System.out.println("Hewan tidak ditemukan atau sudah tidak tersedia.");
        } else {
            animal.tampilkanDetail();
        }
    }

    private static void ajukanAdopsi(Adopter adopter) {
        tampilkanKatalog();
        int id = bacaInt("Masukkan ID hewan yang ingin diadopsi: ");
        Animal animal = sistem.cariHewanById(id);
        if (animal == null || !animal.getStatusAdopsi().equals(Animal.TERSEDIA)) {
            System.out.println("Hewan tidak ditemukan atau tidak tersedia.");
            return;
        }
        if (sistem.adaPengajuanMenunggu(animal.getId())) {
            System.out.println(
                    "Hewan ini sedang memiliki pengajuan adopsi lain yang menunggu diproses.");
            return;
        }
        String alamat = bacaTeksBerhuruf("Alamat tempat tinggal: ", false);
        String alasan = bacaTeksBerhuruf("Alasan ingin mengadopsi: ", false);
        if (sistem.ajukanAdopsi(animal, adopter, alamat, alasan)) {
            int jumlah = sistem.getDaftarAdopsi().size();
            Adoption terbaru = sistem.getDaftarAdopsi().get(jumlah - 1);
            System.out.println("Pengajuan berhasil dikirim. ID pengajuan: " + terbaru.getId());
        } else {
            System.out.println("Pengajuan gagal dikirim.");
        }
    }

    private static void tampilkanStatusAdopsi(Adopter adopter) {
        System.out.println("\n--- STATUS PENGAJUAN SAYA ---");
        boolean ditemukan = false;
        for (Adoption adoption : sistem.getDaftarAdopsi()) {
            if (adoption.getAdopter().getUsername().equals(adopter.getUsername())) {
                adoption.tampilkanData();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            System.out.println("Kamu belum memiliki pengajuan adopsi.");
        }
    }

    // ==================== INPUT DAN VALIDASI ====================
    private static String bacaTeks(String pesan) {
        System.out.print(pesan);
        return input.nextLine().trim();
    }

    private static String bacaTeksBerhuruf(String pesan, boolean bolehKosong) {
        while (true) {
            String teks = bacaTeks(pesan);
            if (bolehKosong && teks.isEmpty()) {
                return teks;
            }
            try {
                return Validasi.minimalSatuHuruf(teks, "Isian");
            } catch (IllegalArgumentException kesalahan) {
                System.out.println(kesalahan.getMessage());
            }
        }
    }

    private static String bacaTeksWajib(String pesan) {
        while (true) {
            String teks = bacaTeks(pesan);
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("Input tidak boleh kosong. Silakan coba lagi.");
        }
    }

    private static int bacaInt(String pesan) {
        while (true) {
            System.out.print(pesan);
            String teks = input.nextLine().trim();
            try {
                return Integer.parseInt(teks);
            } catch (NumberFormatException kejadian) {
                System.out.println("Input harus berupa angka. Silakan coba lagi.");
            }
        }
    }

    private static int bacaIntPositif(String pesan) {
        while (true) {
            int angka = bacaInt(pesan);
            if (angka >= 0) {
                return angka;
            }
            System.out.println("Angka tidak boleh negatif.");
        }
    }

    private static String bacaTanggal(String pesan) {
        while (true) {
            String teks = bacaTeksWajib(pesan);
            try {
                LocalDate.parse(teks, Validasi.TANGGAL);
                return teks;
            } catch (DateTimeParseException kejadian) {
                System.out.println(
                        "Format atau tanggal tidak valid! Gunakan dd-MM-yyyy (contoh:"
                                + " 18-11-2026).");
            }
        }
    }
}
