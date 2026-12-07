/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

/** Akun pemohon adopsi dengan kontak yang dicatat pada pengajuan. */
public class Adopter extends User {

    /** Kontak pemohon. */
    private String nomorTelepon;

    /**
     * Membuat objek Adopter dengan data yang diberikan.
     *
     * @param username nama akun
     * @param password kata sandi akun
     * @param nama nama yang ditampilkan
     * @param nomorTelepon nomor kontak adopter
     */
    public Adopter(String username, String password, String nama, String nomorTelepon) {
        super(username, password, nama);
        this.nomorTelepon = nomorTelepon;
    }

    /**
     * Mengembalikan nomor kontak adopter.
     *
     * @return nomor kontak adopter
     */
    public String getNomorTelepon() {
        return nomorTelepon;
    }

    /**
     * Memperbarui nomor kontak adopter.
     *
     * @param nomorTelepon nomor kontak adopter
     */
    public void setNomorTelepon(String nomorTelepon) {
        if (nomorTelepon != null && !nomorTelepon.trim().isEmpty()) {
            this.nomorTelepon = nomorTelepon;
        }
    }

    /** Menampilkan pilihan menu terminal untuk peran akun ini. */
    @Override
    public void tampilkanMenu() {
        System.out.println("\n========== MENU ADOPTER ==========");
        System.out.println("1. Lihat Katalog Hewan");
        System.out.println("2. Cari Hewan");
        System.out.println("3. Lihat Detail Hewan");
        System.out.println("4. Ajukan Adopsi");
        System.out.println("5. Lihat Status Pengajuan");
        System.out.println("6. Logout");
        System.out.print("Pilih menu: ");
    }
}

