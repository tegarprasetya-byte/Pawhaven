/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.io.Serializable;

/**
 * Isian milik satu pengajuan pada saat adopter mengirim formulir.
 *
 * @param alamat alamat tempat tinggal yang diisikan pemohon
 * @param alasan alasan pemohon ingin mengadopsi hewan
 */
record DetailPengajuan(String alamat, String alasan) implements Serializable {

    DetailPengajuan {
        alamat = Validasi.wajib(alamat, "Alamat");
        alasan = Validasi.wajib(alasan, "Alasan");
    }
}

