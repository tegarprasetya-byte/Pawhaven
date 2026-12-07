/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Salinan objek hewan untuk dilihat terpisah dari katalog aktif. */
public final class ArsipKatalog {

    private final Path file;

    /**
     * Menentukan lokasi penyimpanan arsip.
     * @param file lokasi arsip DAT
     */
    public ArsipKatalog(Path file) {
        this.file = file;
    }

    /**
     * Menyimpan salinan objek hewan secara atomik jika didukung sistem berkas.
     * @param data daftar hewan aktif
     * @throws IOException jika arsip gagal ditulis
     */
    public void simpan(List<Animal> data) throws IOException {
        FileHandler.gantiFile(
                file,
                sementara -> {
                    try (ObjectOutputStream out =
                            new ObjectOutputStream(Files.newOutputStream(sementara))) {
                        out.writeObject(new ArrayList<>(data));
                    }
                });
    }

    /**
     * Membaca arsip baru atau arsip bawaan lama.
     * @return salinan objek hewan
     * @throws IOException jika arsip tidak ada, rusak, atau tidak sesuai
     */
    public List<Animal> baca() throws IOException {
        // Arsip bawaan menyimpan daftar hewan sebagai objek pertama.
        Path lama = file.toAbsolutePath().getParent().getParent().resolve("pawhaven_data.dat");
        Path sumber = Files.notExists(file) ? lama : file;
        if (Files.notExists(sumber)) {
            throw new IOException("Belum ada arsip katalog.");
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(sumber)) {
            @Override
            protected Class<?> resolveClass(ObjectStreamClass deskripsi)
                    throws IOException, ClassNotFoundException {
                // Arsip lama menggunakan package sebelum pemisahan MVC.
                if (deskripsi.getName().equals("com.mycompany.pawhaven.Animal")) {
                    return Animal.class;
                }
                return super.resolveClass(deskripsi);
            }
        }) {
            in.setObjectInputFilter(
                    ObjectInputFilter.Config.createFilter(
                            "maxdepth=8;maxrefs=1000000;maxarray=100000;java.util.ArrayList;java.lang.Object;com.mycompany.pawhaven.model.Animal;!*"));
            Object objek = in.readObject();
            if (!(objek instanceof ArrayList<?> daftar)) {
                throw new IOException("Isi arsip bukan daftar hewan.");
            }
            List<Animal> hasil = new ArrayList<>();
            for (Object item : daftar) {
                if (!(item instanceof Animal hewan)) {
                    throw new IOException("Arsip berisi data selain hewan.");
                }
                hasil.add(hewan);
            }
            return hasil;
        } catch (ClassNotFoundException kejadian) {
            throw new IOException("Kelas di dalam arsip tidak dikenali.", kejadian);
        }
    }
}

