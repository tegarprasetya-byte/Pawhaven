/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

/**
 *
 * @author LENOVO
 */
public class Adoption {
    private int id;
    private Animal animal;
    private Adopter adopter;
    private String alamat;
    private String alasan;
    private String status;

    public Adoption(int id, Animal animal, Adopter adopter, String alamat, String alasan) {
        this.id = id;
        this.animal = animal;
        this.adopter = adopter;
        this.alamat = alamat;
        this.alasan = alasan;
        this.status = "Menunggu";
    }

    public int getId() { return id; }
    public Animal getAnimal() { return animal; }
    public Adopter getAdopter() { return adopter; }
    public String getAlamat() { return alamat; }
    public String getAlasan() { return alasan; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()) this.status = status;
    }

    public void tampilkanData() {
        System.out.println("--------------------------------");
        System.out.println("ID Pengajuan : " + id);
        System.out.println("Adopter      : " + adopter.getNama());
        System.out.println("Hewan        : " + animal.getNama() + " (ID " + animal.getId() + ")");
        System.out.println("Alamat       : " + alamat);
        System.out.println("Alasan       : " + alasan);
        System.out.println("Status       : " + status);
        System.out.println("--------------------------------");
    }
}