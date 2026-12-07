/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.Serializable;

/** Satu kegiatan perawatan untuk seekor hewan pada tanggal tertentu. */
public class CareRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nomor unik pada berkas data. */
    private int id;

    /** Hewan yang dirujuk oleh catatan ini. */
    private Animal animal;

    /** Kegiatan yang dilakukan untuk hewan. */
    private String jenisPerawatan;

    /** Tanggal kegiatan dalam format dd-MM-yyyy. */
    private String tanggal;

    /** Catatan pelaksanaan kegiatan. */
    private String keterangan;

    /**
     * Membuat objek CareRecord dengan data yang diberikan.
     *
     * @param id ID numerik data
     * @param animal hewan yang terkait
     * @param jenisPerawatan jenis kegiatan perawatan
     * @param tanggal tanggal perawatan dalam format dd-MM-yyyy
     * @param keterangan catatan kegiatan
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     */
    public CareRecord(
            int id, Animal animal, String jenisPerawatan, String tanggal, String keterangan) {
        this.id = id;
        this.animal = animal;
        this.jenisPerawatan = Validasi.wajib(jenisPerawatan, "Jenis perawatan");
        this.tanggal = Validasi.tanggal(tanggal);
        this.keterangan = Validasi.wajib(keterangan, "Keterangan");
    }

    /**
     * Mengembalikan ID numerik.
     *
     * @return ID numerik
     */
    public int getId() {
        return id;
    }

    /**
     * Mengembalikan hewan yang dirujuk.
     *
     * @return hewan yang dirujuk
     */
    public Animal getAnimal() {
        return animal;
    }

    /**
     * Mengembalikan jenis kegiatan perawatan.
     *
     * @return jenis kegiatan perawatan
     */
    public String getJenisPerawatan() {
        return jenisPerawatan;
    }

    /**
     * Mengembalikan tanggal kegiatan.
     *
     * @return tanggal kegiatan
     */
    public String getTanggal() {
        return tanggal;
    }

    /**
     * Mengembalikan catatan perawatan.
     *
     * @return catatan perawatan
     */
    public String getKeterangan() {
        return keterangan;
    }

    /** Mencetak ringkasan data ke terminal. */
    public void tampilkanData() {
        System.out.println("--------------------------------");
        System.out.println("ID Perawatan : " + id);
        System.out.println("Hewan        : " + animal.getNama() + " (ID " + animal.getId() + ")");
        System.out.println("Jenis        : " + jenisPerawatan);
        System.out.println("Tanggal      : " + tanggal);
        System.out.println("Keterangan   : " + keterangan);
        System.out.println("--------------------------------");
    }
}
