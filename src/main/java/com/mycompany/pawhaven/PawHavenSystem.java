/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

/**
 *
 * @author LENOVO
 */
import java.util.ArrayList;

public class PawHavenSystem {
    private ArrayList<Animal> daftarHewan;
    private ArrayList<Adoption> daftarAdopsi;
    private ArrayList<CareRecord> daftarPerawatan;

    private int idHewanBerikutnya = 4;
    private int idAdopsiBerikutnya = 1;
    private int idPerawatanBerikutnya = 1;

    public PawHavenSystem() {
        daftarHewan = new ArrayList<>();
        daftarAdopsi = new ArrayList<>();
        daftarPerawatan = new ArrayList<>();
        isiDataAwal();
    }

    private void isiDataAwal() {
        daftarHewan.add(new Animal(1, "Milo", "Kucing", 8, "Jantan",
                "Sehat, sudah diperiksa", "Tersedia"));
        daftarHewan.add(new Animal(2, "Luna", "Kucing", 5, "Betina",
                "Sehat", "Tersedia"));
        daftarHewan.add(new Animal(3, "Bruno", "Anjing", 12, "Jantan",
                "Dalam pemulihan ringan", "Tersedia"));
    }

    public ArrayList<Animal> getDaftarHewan() {
        return daftarHewan;
    }

    public ArrayList<Adoption> getDaftarAdopsi() {
        return daftarAdopsi;
    }

    public ArrayList<CareRecord> getDaftarPerawatan() {
        return daftarPerawatan;
    }

    public Animal cariHewanById(int id) {
        for (Animal animal : daftarHewan) {
            if (animal.getId() == id) return animal;
        }
        return null;
    }

    public void tambahHewan(String nama, String jenis, int usia, String kelamin,
                            String kesehatan) {
        Animal animal = new Animal(idHewanBerikutnya++, nama, jenis, usia,
                kelamin, kesehatan, "Tersedia");
        daftarHewan.add(animal);
        System.out.println("Data hewan berhasil ditambahkan. ID: " + animal.getId());
    }

    public boolean hapusHewan(int id) {
        Animal animal = cariHewanById(id);
        if (animal == null) return false;

        for (Adoption adoption : daftarAdopsi) {
            if (adoption.getAnimal().getId() == id
                    && adoption.getStatus().equals("Menunggu")) {
                System.out.println("Hewan memiliki pengajuan yang masih menunggu.");
                return false;
            }
        }
        return daftarHewan.remove(animal);
    }

    public boolean adaPengajuanMenunggu(int idHewan) {
        for (Adoption adoption : daftarAdopsi) {
            if (adoption.getAnimal().getId() == idHewan
                    && adoption.getStatus().equals("Menunggu")) return true;
        }
        return false;
    }

    public boolean ajukanAdopsi(Animal animal, Adopter adopter,
                                String alamat, String alasan) {
        if (animal == null || !animal.getStatusAdopsi().equals("Tersedia")) return false;
        if (adaPengajuanMenunggu(animal.getId())) return false;

        Adoption adoption = new Adoption(idAdopsiBerikutnya++, animal,
                adopter, alamat, alasan);
        daftarAdopsi.add(adoption);
        System.out.println("Pengajuan berhasil dikirim. ID pengajuan: " + adoption.getId());
        return true;
    }

    public Adoption cariAdopsiById(int id) {
        for (Adoption adoption : daftarAdopsi) {
            if (adoption.getId() == id) return adoption;
        }
        return null;
    }

    public boolean prosesAdopsi(int id, String keputusan) {
        Adoption adoption = cariAdopsiById(id);
        if (adoption == null || !adoption.getStatus().equals("Menunggu")) return false;

        if (keputusan.equalsIgnoreCase("setuju")) {
            adoption.setStatus("Disetujui");
            adoption.getAnimal().setStatusAdopsi("Diadopsi");
        } else if (keputusan.equalsIgnoreCase("tolak")) {
            adoption.setStatus("Ditolak");
        } else {
            return false;
        }
        return true;
    }

    public void tambahPerawatan(Animal animal, String jenis, String tanggal,
                               String keterangan) {
        CareRecord record = new CareRecord(idPerawatanBerikutnya++, animal,
                jenis, tanggal, keterangan);
        daftarPerawatan.add(record);
        System.out.println("Catatan perawatan berhasil disimpan.");
    }

    public boolean adaRiwayatPerawatan() {
        return !daftarPerawatan.isEmpty();
    }
}
