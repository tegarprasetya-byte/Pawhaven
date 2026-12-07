/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.Serializable;

/** Pengajuan yang menghubungkan pemohon dengan hewan dan memiliki detail formulirnya sendiri. */
public class Adoption implements Serializable {

    /** Pengajuan belum diputuskan. */
    public static final String MENUNGGU = "Menunggu";

    /** Pengajuan diterima admin. */
    public static final String DISETUJUI = "Disetujui";

    /** Pengajuan ditolak admin. */
    public static final String DITOLAK = "Ditolak";

    private static final long serialVersionUID = 1L;

    /** Nomor unik pada berkas data. */
    private int id;

    /** Hewan yang dirujuk oleh catatan ini. */
    private Animal animal;

    /** Pemohon yang mengirim pengajuan. */
    private Adopter adopter;

    /** Alamat dan alasan pada waktu pengajuan. */
    private final DetailPengajuan detail;

    /** Keputusan atas pengajuan. */
    private String status;

    /**
     * Membuat objek Adoption dengan data yang diberikan.
     *
     * @param id ID numerik data
     * @param animal hewan yang terkait
     * @param adopter pemilik pengajuan
     * @param alamat alamat tempat tinggal pemohon
     * @param alasan alasan pengajuan adopsi
     * @throws IllegalArgumentException jika isian tidak memenuhi aturan data
     */
    public Adoption(int id, Animal animal, Adopter adopter, String alamat, String alasan) {
        this.id = id;
        this.animal = animal;
        this.adopter = adopter;
        this.detail = new DetailPengajuan(alamat, alasan);
        this.status = Adoption.MENUNGGU;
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
     * Mengembalikan pemohon adopsi.
     *
     * @return pemohon adopsi
     */
    public Adopter getAdopter() {
        return adopter;
    }

    /**
     * Mengembalikan alamat pemohon saat mengajukan.
     *
     * @return alamat pemohon saat mengajukan
     */
    public String getAlamat() {
        return detail.alamat();
    }

    /**
     * Mengembalikan alasan pemohon.
     *
     * @return alasan pemohon
     */
    public String getAlasan() {
        return detail.alasan();
    }

    /**
     * Mengembalikan status pengajuan.
     *
     * @return status pengajuan
     */
    public String getStatus() {
        return status;
    }

    /**
     * Memperbarui status pengajuan.
     *
     * @param status status pengajuan
     */
    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()) {
            this.status = status;
        }
    }

    /** Mencetak ringkasan data ke terminal. */
    public void tampilkanData() {
        System.out.println("--------------------------------");
        System.out.println("ID Pengajuan : " + id);
        System.out.println("Adopter      : " + adopter.getNama());
        System.out.println("Hewan        : " + animal.getNama() + " (ID " + animal.getId() + ")");
        System.out.println("Alamat       : " + getAlamat());
        System.out.println("Alasan       : " + getAlasan());
        System.out.println("Status       : " + status);
        System.out.println("--------------------------------");
    }
}
