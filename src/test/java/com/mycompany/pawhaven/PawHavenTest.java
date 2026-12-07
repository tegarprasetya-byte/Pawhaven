/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

import com.mycompany.pawhaven.controller.PawHavenController;
import com.mycompany.pawhaven.model.Adopter;
import com.mycompany.pawhaven.model.Adoption;
import com.mycompany.pawhaven.model.Animal;
import com.mycompany.pawhaven.model.DataHewan;
import com.mycompany.pawhaven.model.Validasi;
import com.mycompany.pawhaven.model.PawHavenSystem;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Skenario model dan controller dengan direktori TXT tersendiri untuk setiap tes. */
class PawHavenTest {

    @Test
    void namaHewanWajibMengandungHurufSaatTambahDanUbah() {
        for (String nama : List.of("123", "!@#", "  ", "12-34", "🐱")) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> sistem.tambahHewan(nama, "Kucing", 2, "Jantan", "Sehat"));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> sistem.ubahHewan(1, nama, "Kucing", 2, "Jantan", "Sehat"));
        }
        assertEquals("Milo", milo.getNama());
        assertEquals(3, sistem.getDaftarHewan().size());
        assertEquals("A1", sistem.tambahHewan(" A1 ", "Kucing", 2, "Jantan", "Sehat").getNama());
        assertTrue(sistem.ubahHewan(1, "é", "Kucing", 2, "Jantan", "Sehat"));
    }

    @Test
    void alamatDanAlasanMasingMasingWajibMengandungHuruf() {
        for (String isian : List.of("123", "!@#", "  ", "12-34")) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> sistem.ajukanAdopsi(milo, pemohon, isian, "Merawat"));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> sistem.ajukanAdopsi(milo, pemohon, "Jl. Mawar 1", isian));
        }
        assertTrue(sistem.getDaftarAdopsi().isEmpty());
        assertTrue(sistem.ajukanAdopsi(milo, pemohon, " A1 ", " B2 "));
        assertEquals("A1", sistem.cariAdopsiById(1).getAlamat());
        assertEquals("B2", sistem.cariAdopsiById(1).getAlasan());
    }

    @Test
    void akunBaruBisaLoginSetelahDataDibukaUlang() {
        kontrol.daftar("tegar", "rahasia123", "Tegar", "08123456789");
        PawHavenSystem sistemBaru = new PawHavenSystem(folder);
        PawHavenController kontrolBaru =
                new PawHavenController(sistemBaru, folder.resolve("katalog.dat"));

        kontrolBaru.login("Adopter", "tegar", "rahasia123");

        assertEquals("Tegar", kontrolBaru.namaPengguna());
        assertTrue(kontrolBaru.statusSaya().isEmpty());
        assertThrows(
                IllegalArgumentException.class,
                () -> kontrolBaru.daftar("TEGAR", "password123", "Duplikat", "08123"));
    }

    @Test
    void akunDemoTetapBisaMasukSetelahPenggunaBaruLogout() {
        kontrol.daftar("tegar", "rahasia123", "Tegar", "08123456789");
        kontrol.login("Adopter", "tegar", "rahasia123");
        kontrol.logout();

        kontrol.login("Adopter", "adopter", "user123");

        assertEquals("Pengguna Demo", kontrol.namaPengguna());
    }

    @TempDir Path folder;

    private PawHavenSystem sistem;

    private PawHavenController kontrol;

    private Animal milo;

    private final Adopter pemohon = new Adopter("adopter", "user123", "Pengguna Demo", "08123");

    @BeforeEach
    void buka() {
        sistem = new PawHavenSystem(folder);
        kontrol = new PawHavenController(sistem, folder.resolve("katalog.dat"));
        milo = sistem.cariHewanById(1);
    }

    @Test
    void loginDanLogoutMengaturNavigasiDanHakAkses() {
        List<String> halaman = new ArrayList<>();
        kontrol.navigasi(halaman::add);
        assertThrows(
                IllegalArgumentException.class, () -> kontrol.login("Admin", "admin", "salah"));
        kontrol.login("Adopter", "adopter", "user123");
        assertThrows(IllegalArgumentException.class, kontrol::hewan);
        assertEquals(List.of(milo), kontrol.katalog(" MI "));
        kontrol.logout();
        assertThrows(IllegalArgumentException.class, kontrol::statusSaya);
        assertEquals(List.of("Adopter", "Login"), halaman);
    }

    @Test
    void ubahMelaluiControllerTersimpanDanHapusMemperbaruiIndeks() {
        kontrol.login("Admin", "admin", "admin123");
        kontrol.tambah("Kiko", "Kucing", 0, "Jantan", "Sehat");
        Animal kiko = sistem.getDaftarHewan().getLast();
        kontrol.ubah(kiko, "Kiki", "Kucing", 2, "Betina", "Sehat");
        assertEquals("Kiki", new PawHavenSystem(folder).cariHewanById(kiko.getId()).getNama());
        assertTrue(kontrol.hapus(kiko));
        assertNull(sistem.cariHewanById(kiko.getId()));
        assertNull(new PawHavenSystem(folder).cariHewanById(kiko.getId()));
    }

    @Test
    void usiaNolDiterimaDanUsiaNegatifDitolakTanpaPerubahan() {
        assertTrue(sistem.ubahHewan(1, "Milo", "Kucing", 0, "Jantan", "Sehat"));
        assertThrows(
                IllegalArgumentException.class,
                () -> sistem.ubahHewan(1, "Ganti", "Kucing", -1, "Jantan", "Sehat"));
        assertEquals("Milo", milo.getNama());
        assertEquals(0, new PawHavenSystem(folder).cariHewanById(1).getUsia());
    }

    @Test
    void pengajuanDuplikatDitolakDanPersetujuanBertahanSetelahRestart() throws IOException {
        kontrol.login("Adopter", "adopter", "user123");
        assertTrue(kontrol.ajukan(milo, "Jl. Mawar | 2", "Pernah merawat\nkucing."));
        assertFalse(kontrol.ajukan(milo, "Alamat", "Alasan"));
        Adoption a = kontrol.statusSaya().getFirst();
        kontrol.logout();
        kontrol.login("Admin", "admin", "admin123");
        assertNotNull(kontrol.kendalaHapus(milo));
        assertTrue(kontrol.proses(a, "setuju"));
        assertFalse(kontrol.proses(a, "tolak"));
        assertTrue(Files.readString(folder.resolve("hewan.txt")).contains("|Diadopsi"));
        PawHavenSystem ulang = new PawHavenSystem(folder);
        Adoption tersimpan = ulang.cariAdopsiById(a.getId());
        assertEquals("Disetujui", tersimpan.getStatus());
        assertSame(ulang.cariHewanById(1), tersimpan.getAnimal());
        assertEquals("Diadopsi", tersimpan.getAnimal().getStatusAdopsi());
        assertEquals("Jl. Mawar | 2", tersimpan.getAlamat());
        assertEquals("Pernah merawat\nkucing.", tersimpan.getAlasan());
        assertFalse(ulang.hapusHewan(1));
    }

    @Test
    void penolakanMembukaPengajuanBaru() {
        assertTrue(sistem.ajukanAdopsi(milo, pemohon, "Rumah", "Merawat"));
        assertFalse(sistem.prosesAdopsi(1, "salah"));
        assertTrue(sistem.prosesAdopsi(1, "tolak"));
        assertEquals("Ditolak", sistem.cariAdopsiById(1).getStatus());
        assertTrue(sistem.ajukanAdopsi(milo, pemohon, "Rumah", "Merawat"));
    }

    @Test
    void riwayatHanyaMilikAdopterYangMasuk() {
        sistem.ajukanAdopsi(milo, new Adopter("lain", "", "Adopter lain", ""), "Rumah", "Merawat");
        kontrol.login("Adopter", "adopter", "user123");
        assertTrue(kontrol.statusSaya().isEmpty());
        assertThrows(
                IllegalArgumentException.class,
                () -> kontrol.ajukan(sistem.cariHewanById(2), " ", "Merawat"));
    }

    @Test
    void tanggalKabisatDanRelasiPerawatanDiperiksa() {
        kontrol.login("Admin", "admin", "admin123");
        assertThrows(
                IllegalArgumentException.class,
                () -> kontrol.catat(milo, "Vaksinasi", "29-02-2025", "Sehat"));
        kontrol.catat(milo, "Vaksinasi", "29-02-2024", "Sehat");
        PawHavenSystem ulang = new PawHavenSystem(folder);
        assertSame(ulang.cariHewanById(1), ulang.getDaftarPerawatan().getFirst().getAnimal());
        assertFalse(ulang.hapusHewan(1));
    }

    @Test
    void arsipMemuatObjekTerpisahDariDataAktif() {
        kontrol.login("Admin", "admin", "admin123");
        kontrol.simpanArsip();
        kontrol.ubah(milo, "Milo Baru", "Kucing", 9, "Jantan", "Sehat");
        Animal salinan = kontrol.bacaArsip().getFirst();
        assertEquals("Milo", salinan.getNama());
        assertNotSame(milo, salinan);
    }

    @Test
    void fileRusakDilaporkanTanpaDitimpa() throws IOException {
        Path file = folder.resolve("hewan.txt");
        Files.writeString(file, "baris rusak");
        assertThrows(UncheckedIOException.class, () -> new PawHavenSystem(folder));
        assertEquals("baris rusak", Files.readString(file));
    }

    @Test
    void gagalSimpanTidakMengubahMemoriAtauNomorBerikutnya() throws IOException {
        Path file = folder.resolve("hewan.txt");
        Files.move(file, folder.resolve("cadangan.txt"));
        Files.createDirectory(file);
        assertThrows(
                UncheckedIOException.class,
                () -> sistem.tambahHewan("Kiko", "Kucing", 1, "Jantan", "Sehat"));
        assertNull(sistem.cariHewanById(4));
        Files.delete(file);
        Files.move(folder.resolve("cadangan.txt"), file);
        assertEquals(4, sistem.tambahHewan("Kiko", "Kucing", 1, "Jantan", "Sehat").getId());
    }

    @Test
    void gagalMenulisKeputusanMemulihkanStatusHewan() throws IOException {
        sistem.ajukanAdopsi(milo, pemohon, "Rumah", "Merawat");
        Path file = folder.resolve("adopsi.txt");
        Files.move(file, folder.resolve("cadangan.txt"));
        Files.createDirectory(file);
        assertThrows(UncheckedIOException.class, () -> sistem.prosesAdopsi(1, "setuju"));
        assertEquals("Tersedia", milo.getStatusAdopsi());
        assertEquals("Menunggu", sistem.cariAdopsiById(1).getStatus());
        assertFalse(Files.readString(folder.resolve("hewan.txt")).contains("|Diadopsi"));
    }

    @Test
    void persetujuanTerputusDiselaraskanDariKeputusanTersimpan() throws IOException {
        sistem.ajukanAdopsi(milo, pemohon, "Rumah", "Merawat");
        Path file = folder.resolve("hewan.txt");
        Files.writeString(file, Files.readString(file).replaceFirst("Tersedia", "Diadopsi"));
        assertEquals("Tersedia", new PawHavenSystem(folder).cariHewanById(1).getStatusAdopsi());
        assertFalse(Files.readString(file).contains("|Diadopsi"));
    }

    @Test
    void objekDataHewanDipakaiUntukTambahDanUbah() {
        // Arrange
        kontrol.login("Admin", "admin", "admin123");
        DataHewan baru = new DataHewan(" Kiko ", "Kucing", 0, "Jantan", "Sehat");

        // Act
        kontrol.tambah(baru);
        Animal hewan = sistem.getDaftarHewan().getLast();
        kontrol.ubah(hewan, new DataHewan("Kiki", "Kucing", 2, "Betina", "Sehat"));

        // Assert
        assertEquals("Kiki", hewan.getNama());
        assertEquals(2, new PawHavenSystem(folder).cariHewanById(hewan.getId()).getUsia());
    }

    @Test
    void validasiMenolakNullDanMenerimaUsiaNol() {
        // Arrange & Act & Assert: masukan batas dan exception pada unit Validasi.
        assertEquals(0, Validasi.usia(0));
        assertThrows(IllegalArgumentException.class, () -> Validasi.usia(-1));
        assertThrows(IllegalArgumentException.class, () -> Validasi.wajib(null, "Nama"));
        assertThrows(IllegalArgumentException.class,
                () -> new DataHewan("123", "Kucing", 0, "Jantan", "Sehat"));
    }

    @Test
    void passwordEnamKarakterDiterimaDanLimaDitolak() {
        // Arrange
        String username = "batas";

        // Act & Assert: masukan pendek tidak tersimpan, batas minimum diterima.
        assertThrows(IllegalArgumentException.class,
                () -> kontrol.daftar(username, "12345", "Batas", "08123"));
        assertNull(sistem.cariAkun(username));
        kontrol.daftar(username, "123456", "Batas", "08123");
        assertNotNull(new PawHavenSystem(folder).cariAkun(username));
    }

    @Test
    void sesiKosongDanPilihanNullDitolakTanpaCrash() {
        // Arrange
        kontrol.logout();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, kontrol::namaPengguna);
        kontrol.login("Admin", "admin", "admin123");
        assertThrows(IllegalArgumentException.class, () -> kontrol.hapus(null));
        assertThrows(IllegalArgumentException.class, () -> kontrol.proses(null, "setuju"));
        kontrol.logout();
        assertThrows(IllegalArgumentException.class, kontrol::statusSaya);
    }

    @Test
    void modelKatalogMenyembunyikanHewanYangSudahDiadopsi() {
        // Arrange
        sistem.ajukanAdopsi(milo, pemohon, "Rumah", "Merawat");
        sistem.prosesAdopsi(1, "setuju");
        kontrol.login("Adopter", "adopter", "user123");

        // Act
        List<Animal> hasil = kontrol.katalog(" MI ");

        // Assert
        assertTrue(hasil.isEmpty());
        assertEquals(2, kontrol.katalog("").size());
        assertThrows(IllegalArgumentException.class, () -> kontrol.katalog(null));
    }
}
