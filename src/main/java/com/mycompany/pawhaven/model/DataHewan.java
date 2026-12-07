/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

/**
 * Mengelompokkan masukan tambah dan ubah hewan agar urutan parameter tidak mudah tertukar.
 * @param nama nama hewan
 * @param jenis jenis hewan
 * @param usia usia dalam bulan
 * @param kelamin jenis kelamin
 * @param kesehatan kondisi kesehatan
 */
public record DataHewan(String nama, String jenis, int usia, String kelamin, String kesehatan) {
    /**
     * Membuat objek masukan dengan validasi yang sama untuk tambah dan ubah.
     * @throws IllegalArgumentException jika isian tidak valid
     */
    public DataHewan {
        nama = Validasi.minimalSatuHuruf(nama, "Nama hewan");
        jenis = Validasi.wajib(jenis, "Jenis");
        usia = Validasi.usia(usia);
        kelamin = Validasi.wajib(kelamin, "Jenis kelamin");
        kesehatan = Validasi.wajib(kesehatan, "Kondisi kesehatan");
    }
}
