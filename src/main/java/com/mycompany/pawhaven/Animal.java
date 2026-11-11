/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

/**
 *
 * @author LENOVO
 */
public class Animal {
    private int id;
    private String nama;
    private String jenis;
    private int usia;
    private String jenisKelamin;
    private String kondisiKesehatan;
    private String statusAdopsi;

    public Animal(int id, String nama, String jenis, int usia,
                  String jenisKelamin, String kondisiKesehatan, String statusAdopsi) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.usia = usia;
        this.jenisKelamin = jenisKelamin;
        this.kondisiKesehatan = kondisiKesehatan;
        this.statusAdopsi = statusAdopsi;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public int getUsia() { return usia; }
    public String getJenisKelamin() { return jenisKelamin; }
    public String getKondisiKesehatan() { return kondisiKesehatan; }
    public String getStatusAdopsi() { return statusAdopsi; }

    public void setNama(String nama) {
        if (nama != null && !nama.trim().isEmpty()) this.nama = nama;
    }

    public void setJenis(String jenis) {
        if (jenis != null && !jenis.trim().isEmpty()) this.jenis = jenis;
    }

    public void setUsia(int usia) {
        if (usia >= 0) this.usia = usia;
    }

    public void setJenisKelamin(String jenisKelamin) {
        if (jenisKelamin != null && !jenisKelamin.trim().isEmpty()) {
            this.jenisKelamin = jenisKelamin;
        }
    }

    public void setKondisiKesehatan(String kondisiKesehatan) {
        if (kondisiKesehatan != null && !kondisiKesehatan.trim().isEmpty()) {
            this.kondisiKesehatan = kondisiKesehatan;
        }
    }

    public void setStatusAdopsi(String statusAdopsi) {
        if (statusAdopsi != null && !statusAdopsi.trim().isEmpty()) {
            this.statusAdopsi = statusAdopsi;
        }
    }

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
