/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

/** Pembacaan dan penggantian berkas TXT dalam direktori data aplikasi. */
final class FileHandler {

    final Path folder;

    FileHandler(Path folder) {
        this.folder = folder;
    }

    /** Menuliskan isi pengganti sebelum berkas aktif diperbarui. */
    @FunctionalInterface
    interface Penulis {

        void tulis(Path sementara) throws IOException;
    }

    static void gantiFile(Path tujuan, Penulis penulis) throws IOException {
        Files.createDirectories(tujuan.toAbsolutePath().getParent());
        Path sementara =
                Files.createTempFile(tujuan.toAbsolutePath().getParent(), ".pawhaven-", ".tmp");
        try {
            penulis.tulis(sementara);
            try {
                Files.move(
                        sementara,
                        tujuan,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException kejadian) {
                Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(sementara);
        }
    }

    private <T> void simpan(String nama, String header, List<T> data, Function<T, String> baris) {
        try {
            gantiFile(
                    folder.resolve(nama),
                    sementara -> {
                        try (BufferedWriter penulis = Files.newBufferedWriter(sementara, UTF_8)) {
                            penulis.write("# " + header);
                            penulis.newLine();
                            for (T item : data) {
                                penulis.write(baris.apply(item));
                                penulis.newLine();
                            }
                        }
                    });
        } catch (IOException kejadian) {
            throw new UncheckedIOException("Gagal menyimpan " + nama, kejadian);
        }
    }

    private static String baris(Object... nilai) {
        StringJoiner hasil = new StringJoiner("|");
        for (Object kolom : nilai) {
            hasil.add(escape(String.valueOf(kolom)));
        }
        return hasil.toString();
    }

    void simpanHewan(List<Animal> data) {
        simpan(
                "hewan.txt",
                "id|nama|jenis|usia|jenisKelamin|kondisiKesehatan|statusAdopsi",
                data,
                hewan ->
                        baris(
                                hewan.getId(),
                                hewan.getNama(),
                                hewan.getJenis(),
                                hewan.getUsia(),
                                hewan.getJenisKelamin(),
                                hewan.getKondisiKesehatan(),
                                hewan.getStatusAdopsi()));
    }

    void simpanAdopsi(List<Adoption> data) {
        simpan(
                "adopsi.txt",
                "id|idHewan|usernameAdopter|namaAdopter|teleponAdopter|alamat|alasan|status",
                data,
                pengajuan ->
                        baris(
                                pengajuan.getId(),
                                pengajuan.getAnimal().getId(),
                                pengajuan.getAdopter().getUsername(),
                                pengajuan.getAdopter().getNama(),
                                pengajuan.getAdopter().getNomorTelepon(),
                                pengajuan.getAlamat(),
                                pengajuan.getAlasan(),
                                pengajuan.getStatus()));
    }

    void simpanPerawatan(List<CareRecord> data) {
        simpan(
                "perawatan.txt",
                "id|idHewan|jenisPerawatan|tanggal|keterangan",
                data,
                perawatan ->
                        baris(
                                perawatan.getId(),
                                perawatan.getAnimal().getId(),
                                perawatan.getJenisPerawatan(),
                                perawatan.getTanggal(),
                                perawatan.getKeterangan()));
    }

    void simpanAkun(List<Adopter> data) {
        simpan(
                "akun.txt",
                "username|password|nama|nomorTelepon",
                data,
                akun ->
                        baris(
                                akun.getUsername(),
                                akun.getPassword(),
                                akun.getNama(),
                                akun.getNomorTelepon()));
    }

    ArrayList<Adopter> muatAkun() {
        ArrayList<Adopter> daftarAkun = new ArrayList<>();
        Path fileAkun = folder.resolve("akun.txt");
        if (Files.notExists(fileAkun)) {
            return daftarAkun;
        }
        // Akun memakai username sebagai kunci, sedangkan data hewan memakai ID angka.
        Set<String> usernameTerpakai = new HashSet<>();
        try (BufferedReader pembaca = Files.newBufferedReader(fileAkun, UTF_8)) {
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                if (baris.isBlank() || baris.startsWith("#")) {
                    continue;
                }
                List<String> kolom = parseBaris(baris);
                if (kolom.size() != 4) {
                    throw new IOException("Jumlah kolom akun harus empat.");
                }
                String username = kolom.get(0);
                String password = kolom.get(1);
                String nama = kolom.get(2);
                String telepon = kolom.get(3);
                if (username.isBlank()
                        || !usernameTerpakai.add(username.toLowerCase(Locale.ROOT))) {
                    throw new IOException("Username kosong atau ganda dalam akun.txt.");
                }
                daftarAkun.add(new Adopter(username, password, nama, telepon));
            }
        } catch (IOException kesalahan) {
            throw new UncheckedIOException(
                    "Gagal membaca akun.txt: " + kesalahan.getMessage(), kesalahan);
        }
        return daftarAkun;
    }

    private <T> ArrayList<T> baca(
            String nama, int jumlahKolom, Function<List<String>, T> konversi) {
        ArrayList<T> hasil = new ArrayList<>();
        Path path = folder.resolve(nama);
        if (Files.notExists(path)) {
            return hasil;
        }
        Set<Integer> idTerpakai = new HashSet<>();
        try (BufferedReader pembaca = Files.newBufferedReader(path, UTF_8)) {
            String teks;
            int nomor = 0;
            while ((teks = pembaca.readLine()) != null) {
                nomor++;
                if (teks.isBlank() || teks.startsWith("#")) {
                    continue;
                }
                try {
                    List<String> kolom = parseBaris(teks);
                    if (kolom.size() != jumlahKolom) {
                        throw new IllegalArgumentException("Jumlah kolom salah.");
                    }
                    int id = Integer.parseInt(kolom.getFirst());
                    if (id < 1 || !idTerpakai.add(id)) {
                        throw new IllegalArgumentException("ID tidak valid atau ganda.");
                    }
                    hasil.add(konversi.apply(kolom));
                } catch (IllegalArgumentException kejadian) {
                    throw new IOException(
                            nama + " baris " + nomor + ": " + kejadian.getMessage(), kejadian);
                }
            }
        } catch (IOException kejadian) {
            throw new UncheckedIOException(
                    "Gagal membaca " + nama + ": " + kejadian.getMessage(), kejadian);
        }
        return hasil;
    }

    ArrayList<Animal> muatHewan() {
        return baca(
                "hewan.txt",
                7,
                kolom -> {
                    int id = Integer.parseInt(kolom.get(0));
                    String nama = kolom.get(1);
                    String jenis = kolom.get(2);
                    int usia = Integer.parseInt(kolom.get(3));
                    String jenisKelamin = kolom.get(4);
                    String kondisiKesehatan = kolom.get(5);
                    String statusAdopsi = kolom.get(6);
                    return new Animal(
                            id, nama, jenis, usia, jenisKelamin, kondisiKesehatan, statusAdopsi);
                });
    }

    private Animal hewan(Map<Integer, Animal> indeks, String id) {
        Animal hewan = indeks.get(Integer.parseInt(id));
        if (hewan == null) {
            throw new IllegalArgumentException("ID hewan " + id + " tidak ditemukan.");
        }
        return hewan;
    }

    ArrayList<Adoption> muatAdopsi(Map<Integer, Animal> indeks) {
        return baca(
                "adopsi.txt",
                8,
                kolom -> {
                    int id = Integer.parseInt(kolom.get(0));
                    Animal hewan = hewan(indeks, kolom.get(1));
                    String username = kolom.get(2);
                    String namaPemohon = kolom.get(3);
                    String telepon = kolom.get(4);
                    String alamat = kolom.get(5);
                    String alasan = kolom.get(6);
                    Adopter pemohon = new Adopter(username, "", namaPemohon, telepon);
                    Adoption pengajuan = new Adoption(id, hewan, pemohon, alamat, alasan);
                    pengajuan.setStatus(kolom.get(7));
                    return pengajuan;
                });
    }

    ArrayList<CareRecord> muatPerawatan(Map<Integer, Animal> indeks) {
        return baca(
                "perawatan.txt",
                5,
                kolom -> {
                    int id = Integer.parseInt(kolom.get(0));
                    Animal hewan = hewan(indeks, kolom.get(1));
                    String jenisPerawatan = kolom.get(2);
                    String tanggal = kolom.get(3);
                    String keterangan = kolom.get(4);
                    return new CareRecord(id, hewan, jenisPerawatan, tanggal, keterangan);
                });
    }

    private static String escape(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private static List<String> parseBaris(String baris) {
        List<String> hasil = new ArrayList<>();
        StringBuilder isiKolom = new StringBuilder();
        boolean setelahBackslash = false;
        for (int i = 0; i < baris.length(); i++) {
            char karakter = baris.charAt(i);
            if (setelahBackslash) {
                if (karakter == 'n') {
                    isiKolom.append('\n');
                } else {
                    isiKolom.append(karakter);
                }
                setelahBackslash = false;
            } else if (karakter == '\\') {
                setelahBackslash = true;
            } else if (karakter == '|') {
                hasil.add(isiKolom.toString());
                isiKolom.setLength(0);
            } else {
                isiKolom.append(karakter);
            }
        }
        if (setelahBackslash) {
            isiKolom.append('\\');
        }
        hasil.add(isiKolom.toString());
        return hasil;
    }
}
