/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.Serializable;

/** Identitas, kondisi kesehatan, dan status adopsi seekor hewan. */
public class Animal implements Serializable {

    /** Hewan belum diadopsi. */
    public static final String TERSEDIA = "Tersedia";

    /** Hewan sudah diadopsi. */
    public static final String DIADOPSI = "Diadopsi";

    private static final long serialVersionUID = 1L;

    /** Nomor unik pada berkas data. */
    private int id;

    /** Nama yang ditampilkan. */
    private String nama;

    /** Jenis hewan dalam katalog. */
    private String jenis;

    /** Usia dalam bulan. */
    private int usia;

    /** Jenis kelamin hewan. */
    private String jenisKelamin;

    /** Keterangan kesehatan terakhir. */
    private String kondisiKesehatan;

    /** Ketersediaan hewan untuk diadopsi. */
    private String statusAdopsi;

    /**
     * Membuat objek Animal dengan data yang diberikan.
     *
     * @param id ID numerik data
     * @param nama nama yang ditampilkan
     * @param jenis jenis hewan
     * @param usia usia dalam bulan, mulai dari nol
     * @param jenisKelamin jenis kelamin hewan
     * @param kondisiKesehatan kondisi kesehatan hewan
     * @param statusAdopsi status adopsi hewan
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     */
    public Animal(
            int id,
            String nama,
            String jenis,
            int usia,
            String jenisKelamin,
            String kondisiKesehatan,
            String statusAdopsi) {
        this.id = id;
        this.nama = Validasi.wajib(nama, "Nama");
        this.jenis = Validasi.wajib(jenis, "Jenis");
        this.usia = Validasi.usia(usia);
        this.jenisKelamin = Validasi.wajib(jenisKelamin, "Jenis kelamin");
        this.kondisiKesehatan = Validasi.wajib(kondisiKesehatan, "Kondisi kesehatan");
        this.statusAdopsi = Validasi.wajib(statusAdopsi, "Status adopsi");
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
     * Mengembalikan nama yang ditampilkan.
     *
     * @return nama yang ditampilkan
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengembalikan jenis hewan.
     *
     * @return jenis hewan
     */
    public String getJenis() {
        return jenis;
    }

    /**
     * Mengembalikan usia hewan dalam bulan.
     *
     * @return usia hewan dalam bulan
     */
    public int getUsia() {
        return usia;
    }

    /**
     * Mengembalikan jenis kelamin hewan.
     *
     * @return jenis kelamin hewan
     */
    public String getJenisKelamin() {
        return jenisKelamin;
    }

    /**
     * Mengembalikan kondisi kesehatan hewan.
     *
     * @return kondisi kesehatan hewan
     */
    public String getKondisiKesehatan() {
        return kondisiKesehatan;
    }

    /**
     * Mengembalikan status adopsi hewan.
     *
     * @return status adopsi hewan
     */
    public String getStatusAdopsi() {
        return statusAdopsi;
    }

    /**
     * Memperbarui nama yang ditampilkan.
     *
     * @param nama nama yang ditampilkan
     */
    public void setNama(String nama) {
        if (nama != null && !nama.trim().isEmpty()) {
            this.nama = nama;
        }
    }

    /**
     * Memperbarui jenis hewan.
     *
     * @param jenis jenis hewan
     */
    public void setJenis(String jenis) {
        if (jenis != null && !jenis.trim().isEmpty()) {
            this.jenis = jenis;
        }
    }

    /**
     * Memperbarui usia hewan dalam bulan.
     *
     * @param usia usia dalam bulan, mulai dari nol
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     */
    public void setUsia(int usia) {
        this.usia = Validasi.usia(usia);
    }

    /**
     * Memperbarui jenis kelamin hewan.
     *
     * @param jenisKelamin jenis kelamin hewan
     */
    public void setJenisKelamin(String jenisKelamin) {
        if (jenisKelamin != null && !jenisKelamin.trim().isEmpty()) {
            this.jenisKelamin = jenisKelamin;
        }
    }

    /**
     * Memperbarui kondisi kesehatan hewan.
     *
     * @param kondisiKesehatan kondisi kesehatan hewan
     */
    public void setKondisiKesehatan(String kondisiKesehatan) {
        if (kondisiKesehatan != null && !kondisiKesehatan.trim().isEmpty()) {
            this.kondisiKesehatan = kondisiKesehatan;
        }
    }

    /**
     * Memperbarui status adopsi hewan.
     *
     * @param statusAdopsi status adopsi hewan
     */
    public void setStatusAdopsi(String statusAdopsi) {
        if (statusAdopsi != null && !statusAdopsi.trim().isEmpty()) {
            this.statusAdopsi = statusAdopsi;
        }
    }

    /** Mencetak identitas dan kondisi hewan ke terminal. */
    public void tampilkanDetail() {
        System.out.println("--------------------------------");
        System.out.println("ID                 : " + id);
        System.out.println("Nama               : " + nama);
        System.out.println("Jenis              : " + jenis);
        System.out.println("Usia               : " + usia + " bulan");
        System.out.println("Jenis Kelamin      : " + jenisKelamin);
        System.out.println("Kondisi Kesehatan  : " + kondisiKesehatan);
        System.out.println("Status Adopsi      : " + statusAdopsi);
        System.out.println("--------------------------------");
    }
}
