/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

/**
 *
 * @author LENOVO
 */
public class Admin extends User {

    public Admin(String username, String password, String nama) {
        super(username, password, nama);
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("\n========== MENU ADMIN ==========");
        System.out.println("1. Tambah Data Hewan");
        System.out.println("2. Lihat Data Hewan");
        System.out.println("3. Ubah Data Hewan");
        System.out.println("4. Hapus Data Hewan");
        System.out.println("5. Lihat Pengajuan Adopsi");
        System.out.println("6. Proses Pengajuan Adopsi");
        System.out.println("7. Tambah Catatan Perawatan");
        System.out.println("8. Lihat Riwayat Perawatan");
        System.out.println("9. Logout");
        System.out.print("Pilih menu: ");
    }
}
