/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Aturan isian yang dipakai oleh model, GUI, dan terminal. */
public final class Validasi {

    /** Format tanggal perawatan dengan pemeriksaan kalender ketat. */
    public static final DateTimeFormatter TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validasi() {}

    /**
     * Memeriksa kolom wajib dan membuang spasi tepi.
     * @param nilai masukan
     * @param label nama kolom
     * @return teks yang sudah dirapikan
     * @throws IllegalArgumentException jika null atau kosong
     */
    public static String wajib(String nilai, String label) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return nilai.trim();
    }

    /**
     * Memeriksa rentang usia hewan.
     * @param bulan usia dalam bulan
     * @return usia yang valid
     * @throws IllegalArgumentException jika negatif
     */
    public static int usia(int bulan) {
        if (bulan < 0) {
            throw new IllegalArgumentException("Usia tidak boleh negatif.");
        }
        return bulan;
    }

    /**
     * Memeriksa isian yang wajib mengandung setidaknya satu huruf.
     * @param nilai masukan teks
     * @param label nama kolom
     * @return teks yang sudah dirapikan
     * @throws IllegalArgumentException jika kosong atau tanpa huruf
     */
    public static String minimalSatuHuruf(String nilai, String label) {
        String teks = wajib(nilai, label);
        for (int karakter : teks.codePoints().toArray()) {
            if (Character.isLetter(karakter)) {
                return teks;
            }
        }
        throw new IllegalArgumentException(label + " harus mengandung minimal satu huruf.");
    }

    /**
     * Memeriksa tanggal dengan kalender yang ketat.
     * @param nilai tanggal dd-MM-yyyy
     * @return tanggal yang valid
     * @throws IllegalArgumentException jika kosong atau tanggal tidak sah
     */
    public static String tanggal(String nilai) {
        try {
            LocalDate.parse(wajib(nilai, "Tanggal"), TANGGAL);
            return nilai.trim();
        } catch (DateTimeParseException kejadian) {
            throw new IllegalArgumentException(
                    "Tanggal tidak valid. Gunakan dd-MM-yyyy.", kejadian);
        }
    }
}
