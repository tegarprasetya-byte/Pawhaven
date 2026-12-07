/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.util.ArrayList;

/** Mengelola registrasi dan penyimpanan akun adopter, terpisah dari katalog. */
final class AkunAdopter {
    private static final int PANJANG_PASSWORD_MINIMAL = 6;
    private final FileHandler berkas;
    private final ArrayList<Adopter> daftarAkun;

    AkunAdopter(FileHandler berkas) {
        this.berkas = berkas;
        this.daftarAkun = berkas.muatAkun();
    }

    Adopter cari(String username) {
        for (Adopter akun : daftarAkun) {
            if (akun.getUsername().equalsIgnoreCase(username)) {
                return akun;
            }
        }
        return null;
    }

    Adopter daftar(String username, String password, String nama, String telepon) {
        String namaAkun = Validasi.wajib(username, "Username");
        if (usernameTerpakai(namaAkun)) {
            throw new IllegalArgumentException("Username sudah digunakan.");
        }
        String sandi = Validasi.wajib(password, "Password");
        if (sandi.length() < PANJANG_PASSWORD_MINIMAL) {
            throw new IllegalArgumentException("Password minimal " + PANJANG_PASSWORD_MINIMAL + " karakter.");
        }
        Adopter akun = new Adopter(namaAkun, sandi,
                Validasi.wajib(nama, "Nama"), Validasi.wajib(telepon, "Nomor telepon"));
        ArrayList<Adopter> salinan = new ArrayList<>(daftarAkun);
        salinan.add(akun);
        // Jangan ubah daftar aktif sebelum penulisan berhasil.
        berkas.simpanAkun(salinan);
        daftarAkun.add(akun);
        return akun;
    }

    private boolean usernameTerpakai(String username) {
        return cari(username) != null || username.equalsIgnoreCase("admin")
                || username.equalsIgnoreCase("adopter");
    }
}

