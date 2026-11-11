/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

/**
 *
 * @author LENOVO
 */
public class CareRecord {
    private int id;
    private Animal animal;
    private String jenisPerawatan;
    private String tanggal;
    private String keterangan;

    public CareRecord(int id, Animal animal, String jenisPerawatan,
                      String tanggal, String keterangan) {
        this.id = id;
        this.animal = animal;
        this.jenisPerawatan = jenisPerawatan;
        this.tanggal = tanggal;
        this.keterangan = keterangan;
    }

    public int getId() { return id; }
    public Animal getAnimal() { return animal; }
    public String getJenisPerawatan() { return jenisPerawatan; }
    public String getTanggal() { return tanggal; }
    public String getKeterangan() { return keterangan; }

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
