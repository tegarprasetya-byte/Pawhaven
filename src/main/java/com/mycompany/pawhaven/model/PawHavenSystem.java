/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/** Model aplikasi yang menjaga hubungan data dan menyimpan perubahan ke TXT. */
public class PawHavenSystem {

    private final FileHandler berkas;

    private final HashMap<Integer, Animal> indeksHewan = new HashMap<>();

    private ArrayList<Animal> daftarHewan;

    private ArrayList<Adoption> daftarAdopsi;

    private ArrayList<CareRecord> daftarPerawatan;

    private final AkunAdopter akunAdopter;

    private int idHewanBerikutnya;

    private int idAdopsiBerikutnya;

    private int idPerawatanBerikutnya;

    /**
     * Membuka data PawHaven dari folder data.
     *
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public PawHavenSystem() {
        this(Path.of("data"));
    }

    /**
     * Membuka data dari direktori pilihan, misalnya direktori sementara untuk tes.
     * @param folder direktori TXT
     * @throws UncheckedIOException jika data tidak bisa dibaca
     */
    public PawHavenSystem(Path folder) {
        berkas = new FileHandler(folder);
        daftarHewan = new ArrayList<>();
        daftarAdopsi = new ArrayList<>();
        daftarPerawatan = new ArrayList<>();
        muatData();
        akunAdopter = new AkunAdopter(berkas);
    }

    private void isiDataAwal() {
        daftarHewan.add(
                new Animal(
                        1,
                        "Milo",
                        "Kucing",
                        8,
                        "Jantan",
                        "Sehat, sudah diperiksa",
                        Animal.TERSEDIA));
        daftarHewan.add(new Animal(2, "Luna", "Kucing", 5, "Betina", "Sehat", Animal.TERSEDIA));
        daftarHewan.add(
                new Animal(
                        3,
                        "Bruno",
                        "Anjing",
                        12,
                        "Jantan",
                        "Dalam pemulihan ringan",
                        Animal.TERSEDIA));
    }

    private void simpanSemua() {
        berkas.simpanHewan(daftarHewan);
        berkas.simpanAdopsi(daftarAdopsi);
        berkas.simpanPerawatan(daftarPerawatan);
    }

    private void muatData() {
        if (Files.notExists(berkas.folder.resolve("hewan.txt"))
                && Files.notExists(berkas.folder.resolve("adopsi.txt"))
                && Files.notExists(berkas.folder.resolve("perawatan.txt"))) {
            isiDataAwal();
            simpanSemua();
        } else {
            daftarHewan = berkas.muatHewan();
        }
        for (Animal a : daftarHewan) {
            indeksHewan.put(a.getId(), a);
        }
        daftarAdopsi = berkas.muatAdopsi(indeksHewan);
        daftarPerawatan = berkas.muatPerawatan(indeksHewan);
        selaraskanStatusHewan();
        idHewanBerikutnya = daftarHewan.stream().mapToInt(Animal::getId).max().orElse(0) + 1;
        idAdopsiBerikutnya = daftarAdopsi.stream().mapToInt(Adoption::getId).max().orElse(0) + 1;
        idPerawatanBerikutnya =
                daftarPerawatan.stream().mapToInt(CareRecord::getId).max().orElse(0) + 1;
    }

    private void selaraskanStatusHewan() {
        // Jika aplikasi berhenti di tengah persetujuan, adopsi.txt menentukan hasil akhirnya.
        HashMap<Animal, String> status = new HashMap<>();
        for (Adoption a : daftarAdopsi) {
            if (Adoption.DISETUJUI.equals(a.getStatus())) {
                status.put(a.getAnimal(), Animal.DIADOPSI);
            }
            if (Adoption.MENUNGGU.equals(a.getStatus())) {
                status.putIfAbsent(a.getAnimal(), Animal.TERSEDIA);
            }
        }
        boolean perluSimpan = false;
        for (var entri : status.entrySet()) {
            if (!entri.getValue().equals(entri.getKey().getStatusAdopsi())) {
                entri.getKey().setStatusAdopsi(entri.getValue());
                perluSimpan = true;
            }
        }
        if (perluSimpan) {
            berkas.simpanHewan(daftarHewan);
        }
    }

    /**
     * Mengembalikan daftar hewan hanya-baca.
     *
     * @return daftar hewan hanya-baca
     */
    public List<Animal> getDaftarHewan() {
        return Collections.unmodifiableList(daftarHewan);
    }

    /**
     * Mengembalikan daftar pengajuan hanya-baca.
     *
     * @return daftar pengajuan hanya-baca
     */
    public List<Adoption> getDaftarAdopsi() {
        return Collections.unmodifiableList(daftarAdopsi);
    }

    /**
     * Mengembalikan daftar catatan perawatan hanya-baca.
     *
     * @return daftar catatan perawatan hanya-baca
     */
    public List<CareRecord> getDaftarPerawatan() {
        return Collections.unmodifiableList(daftarPerawatan);
    }

    /**
     * Mencari akun adopter terdaftar.
     * @param username nama akun yang dicari
     * @return akun yang ditemukan atau null
     */
    public Adopter cariAkun(String username) {
        return akunAdopter.cari(username);
    }

    /**
     * Mendaftarkan akun adopter baru.
     * @param username nama akun unik
     * @param password kata sandi minimal enam karakter
     * @param nama nama yang ditampilkan
     * @param telepon nomor telepon
     * @return akun yang sudah tersimpan
     * @throws IllegalArgumentException jika input tidak valid atau username telah dipakai
     * @throws UncheckedIOException jika penyimpanan gagal
     */
    public Adopter daftarAkun(String username, String password, String nama, String telepon) {
        return akunAdopter.daftar(username, password, nama, telepon);
    }

    /**
     * Menyaring hewan tersedia berdasarkan nama tanpa membedakan kapital.
     * @param kata kata pencarian; string kosong menampilkan semua hewan tersedia
     * @return daftar hasil hanya-baca
     * @throws IllegalArgumentException jika kata bernilai null
     */
    public List<Animal> cariKatalog(String kata) {
        if (kata == null) {
            throw new IllegalArgumentException("Kata pencarian tidak boleh null.");
        }
        String kunci = kata.trim().toLowerCase(Locale.ROOT);
        List<Animal> hasil = new ArrayList<>();
        for (Animal hewan : daftarHewan) {
            if (Animal.TERSEDIA.equals(hewan.getStatusAdopsi())
                    && hewan.getNama().toLowerCase(Locale.ROOT).contains(kunci)) {
                hasil.add(hewan);
            }
        }
        return List.copyOf(hasil);
    }

    /**
     * Mengambil pengajuan milik akun tertentu.
     * @param username nama akun pemohon
     * @return riwayat pengajuan milik akun
     */
    public List<Adoption> riwayatAdopter(String username) {
        List<Adoption> hasil = new ArrayList<>();
        for (Adoption pengajuan : daftarAdopsi) {
            if (pengajuan.getAdopter().getUsername().equals(username)) {
                hasil.add(pengajuan);
            }
        }
        return List.copyOf(hasil);
    }

    /**
     * Mencari hewan melalui indeks ID.
     *
     * @param id ID numerik data
     * @return hewan yang cocok atau null jika ID tidak dikenal
     */
    public Animal cariHewanById(int id) {
        return indeksHewan.get(id);
    }

    /**
     * Menambahkan hewan yang tersedia ke katalog.
     *
     * @param nama nama yang ditampilkan
     * @param jenis jenis hewan
     * @param usia usia dalam bulan, mulai dari nol
     * @param kelamin jenis kelamin hewan
     * @param kesehatan kondisi kesehatan hewan
     * @return hewan yang sudah tersimpan
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public Animal tambahHewan(
            String nama, String jenis, int usia, String kelamin, String kesehatan) {
        return tambahHewan(new DataHewan(nama, jenis, usia, kelamin, kesehatan));
    }

    /**
     * Menyimpan hewan baru dari masukan yang sudah divalidasi.
     * @param data masukan hewan
     * @return hewan yang tersimpan
     * @throws UncheckedIOException jika penyimpanan gagal
     */
    public Animal tambahHewan(DataHewan data) {
        Animal animal = new Animal(idHewanBerikutnya, data.nama(), data.jenis(),
                data.usia(), data.kelamin(), data.kesehatan(), Animal.TERSEDIA);
        ArrayList<Animal> baru = new ArrayList<>(daftarHewan);
        baru.add(animal);
        berkas.simpanHewan(baru);
        daftarHewan.add(animal);
        indeksHewan.put(animal.getId(), animal);
        idHewanBerikutnya++;
        return animal;
    }

    /**
     * Menyimpan revisi dan memperbarui objek yang dirujuk pengajuan dan perawatan.
     *
     * @param id ID numerik data
     * @param nama nama yang ditampilkan
     * @param jenis jenis hewan
     * @param usia usia dalam bulan, mulai dari nol
     * @param kelamin jenis kelamin hewan
     * @param kesehatan kondisi kesehatan hewan
     * @return true jika hewan ditemukan dan diubah
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public boolean ubahHewan(
            int id, String nama, String jenis, int usia, String kelamin, String kesehatan) {
        Animal animal = cariHewanById(id);
        if (animal == null) {
            return false;
        }
        return ubahHewan(id, new DataHewan(nama, jenis, usia, kelamin, kesehatan));
    }

    /**
     * Mengubah hewan melalui objek masukan, tanpa mengganti referensi hewan aktif.
     * @param id ID hewan
     * @param data masukan revisi
     * @return true jika perubahan tersimpan
     * @throws UncheckedIOException jika penyimpanan gagal
     */
    public boolean ubahHewan(int id, DataHewan data) {
        Animal animal = cariHewanById(id);
        if (animal == null) {
            return false;
        }
        Animal revisi = new Animal(id, data.nama(), data.jenis(), data.usia(),
                data.kelamin(), data.kesehatan(), animal.getStatusAdopsi());
        ArrayList<Animal> baru = new ArrayList<>(daftarHewan);
        baru.set(baru.indexOf(animal), revisi);
        berkas.simpanHewan(baru);
        animal.setNama(revisi.getNama());
        animal.setJenis(revisi.getJenis());
        animal.setUsia(revisi.getUsia());
        animal.setJenisKelamin(revisi.getJenisKelamin());
        animal.setKondisiKesehatan(revisi.getKondisiKesehatan());
        return true;
    }

    /**
     * Memeriksa pengajuan aktif untuk seekor hewan.
     *
     * @param idHewan ID hewan dalam katalog
     * @return true jika ada pengajuan berstatus Menunggu
     */
    public boolean adaPengajuanMenunggu(int idHewan) {
        for (Adoption adoption : daftarAdopsi) {
            if (adoption.getAnimal().getId() == idHewan
                    && adoption.getStatus().equals(Adoption.MENUNGGU)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Memeriksa riwayat pengajuan untuk seekor hewan.
     *
     * @param idHewan ID hewan dalam katalog
     * @return true jika ada pengajuan dengan ID hewan ini
     */
    public boolean adaPengajuanTerkait(int idHewan) {
        for (Adoption adoption : daftarAdopsi) {
            if (adoption.getAnimal().getId() == idHewan) {
                return true;
            }
        }
        return false;
    }

    /**
     * Memeriksa catatan perawatan untuk seekor hewan.
     *
     * @param idHewan ID hewan dalam katalog
     * @return true jika ada catatan perawatan terkait
     */
    public boolean adaRiwayatPerawatanHewan(int idHewan) {
        for (CareRecord record : daftarPerawatan) {
            if (record.getAnimal().getId() == idHewan) {
                return true;
            }
        }
        return false;
    }

    /**
     * Menentukan apakah hewan dapat dihapus dari katalog.
     *
     * @param idHewan ID hewan dalam katalog
     * @return alasan penghapusan ditolak atau null jika diizinkan
     */
    public String cekKendalaHapusHewan(int idHewan) {
        if (cariHewanById(idHewan) == null) {
            return "Data hewan tidak ditemukan.";
        }
        if (adaPengajuanMenunggu(idHewan)) {
            return "Hewan masih memiliki pengajuan adopsi yang menunggu diproses.";
        }
        if (adaPengajuanTerkait(idHewan)) {
            return "Hewan sudah memiliki riwayat pengajuan adopsi.";
        }
        if (adaRiwayatPerawatanHewan(idHewan)) {
            return "Hewan sudah memiliki catatan riwayat perawatan.";
        }
        return null;
    }

    /**
     * Menghapus hewan yang belum memiliki riwayat.
     *
     * @param id ID numerik data
     * @return true jika hewan dihapus
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public boolean hapusHewan(int id) {
        if (cekKendalaHapusHewan(id) != null) {
            return false;
        }
        Animal animal = cariHewanById(id);
        ArrayList<Animal> baru = new ArrayList<>(daftarHewan);
        baru.remove(animal);
        berkas.simpanHewan(baru);
        daftarHewan.remove(animal);
        indeksHewan.remove(id);
        return true;
    }

    /**
     * Mencatat pengajuan untuk hewan tersedia yang belum memiliki pengajuan aktif.
     *
     * @param animal hewan yang terkait
     * @param adopter pemilik pengajuan
     * @param alamat alamat tempat tinggal pemohon
     * @param alasan alasan pengajuan adopsi
     * @return true jika pengajuan baru tersimpan
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public boolean ajukanAdopsi(Animal animal, Adopter adopter, String alamat, String alasan) {
        if (adopter == null
                || animal == null
                || indeksHewan.get(animal.getId()) != animal
                || !animal.getStatusAdopsi().equals(Animal.TERSEDIA)) {
            return false;
        }
        if (adaPengajuanMenunggu(animal.getId())) {
            return false;
        }
        alamat = Validasi.minimalSatuHuruf(alamat, "Alamat");
        alasan = Validasi.minimalSatuHuruf(alasan, "Alasan");
        Adoption adoption = new Adoption(idAdopsiBerikutnya, animal, adopter, alamat, alasan);
        ArrayList<Adoption> baru = new ArrayList<>(daftarAdopsi);
        baru.add(adoption);
        berkas.simpanAdopsi(baru);
        daftarAdopsi.add(adoption);
        idAdopsiBerikutnya++;
        return true;
    }

    /**
     * Mencari pengajuan berdasarkan ID.
     *
     * @param id ID numerik data
     * @return pengajuan yang cocok atau null jika tidak ditemukan
     */
    public Adoption cariAdopsiById(int id) {
        for (Adoption adoption : daftarAdopsi) {
            if (adoption.getId() == id) {
                return adoption;
            }
        }
        return null;
    }

    /**
     * Memproses pengajuan yang masih menunggu keputusan admin.
     *
     * @param id ID numerik data
     * @param keputusan pilihan setuju atau tolak
     * @return true jika keputusan tersimpan
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public boolean prosesAdopsi(int id, String keputusan) {
        Adoption adoption = cariAdopsiById(id);
        if (adoption == null || !adoption.getStatus().equals(Adoption.MENUNGGU)) {
            return false;
        }
        String status = statusKeputusan(keputusan);
        if (status == null) {
            return false;
        }
        simpanKeputusan(adoption, status);
        return true;
    }

    private String statusKeputusan(String keputusan) {
        if ("setuju".equalsIgnoreCase(keputusan)) {
            return Adoption.DISETUJUI;
        }
        if ("tolak".equalsIgnoreCase(keputusan)) {
            return Adoption.DITOLAK;
        }
        return null;
    }

    private void simpanKeputusan(Adoption adoption, String status) {
        Animal hewan = adoption.getAnimal();
        String statusLama = hewan.getStatusAdopsi();
        boolean disetujui = Adoption.DISETUJUI.equals(status);
        boolean hewanTersimpan = false;
        try {
            if (disetujui) {
                hewan.setStatusAdopsi(Animal.DIADOPSI);
                berkas.simpanHewan(daftarHewan);
                hewanTersimpan = true;
            }
            adoption.setStatus(status);
            berkas.simpanAdopsi(daftarAdopsi);
        } catch (UncheckedIOException kejadian) {
            adoption.setStatus(Adoption.MENUNGGU);
            hewan.setStatusAdopsi(statusLama);
            if (hewanTersimpan) {
                pulihkanBerkasHewan(kejadian);
            }
            throw kejadian;
        }
    }

    private void pulihkanBerkasHewan(UncheckedIOException penyebab) {
        try {
            berkas.simpanHewan(daftarHewan);
        } catch (UncheckedIOException gagalPulih) {
            penyebab.addSuppressed(gagalPulih);
        }
    }

    /**
     * Menyimpan kegiatan perawatan untuk hewan terdaftar.
     *
     * @param animal hewan yang terkait
     * @param jenis jenis kegiatan perawatan
     * @param tanggal tanggal perawatan dalam format dd-MM-yyyy
     * @param keterangan catatan kegiatan
     * @return catatan yang sudah tersimpan
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     * @throws java.io.UncheckedIOException jika berkas data gagal diakses
     */
    public CareRecord tambahPerawatan(
            Animal animal, String jenis, String tanggal, String keterangan) {
        if (animal == null || indeksHewan.get(animal.getId()) != animal) {
            throw new IllegalArgumentException("Pilih hewan yang terdaftar.");
        }
        CareRecord record =
                new CareRecord(idPerawatanBerikutnya, animal, jenis, tanggal, keterangan);
        ArrayList<CareRecord> baru = new ArrayList<>(daftarPerawatan);
        baru.add(record);
        berkas.simpanPerawatan(baru);
        daftarPerawatan.add(record);
        idPerawatanBerikutnya++;
        return record;
    }

    /**
     * Memeriksa apakah sistem menyimpan kegiatan perawatan.
     *
     * @return true jika ada setidaknya satu catatan
     */
    public boolean adaRiwayatPerawatan() {
        return !daftarPerawatan.isEmpty();
    }
}
