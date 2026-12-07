/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.view;

import com.mycompany.pawhaven.model.Animal;
import com.mycompany.pawhaven.model.DataHewan;

import static com.mycompany.pawhaven.view.Tampilan.tampilkanAlert;

import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/** Form input hewan beserta validasinya, dipakai oleh tombol Tambah dan Ubah. */
final class FormHewan {

    private final TextField txtNama = new TextField();

    private final TextField txtJenis = new TextField();

    private final TextField txtUsia = new TextField();

    private final ComboBox<String> cbKelamin = new ComboBox<>();

    private final TextField txtKesehatan = new TextField();

    // hasil konversi dari txtUsia setelah valid() berhasil
    private int usia;

    FormHewan() {
        txtNama.setPromptText("Contoh: Milo");
        txtJenis.setPromptText("Kucing / Anjing / dll");
        txtUsia.setPromptText("Dalam bulan, contoh: 8");
        cbKelamin.getItems().addAll("Jantan", "Betina");
        cbKelamin.setPromptText("Pilih jenis kelamin");
        cbKelamin.setMaxWidth(Double.MAX_VALUE);
        txtKesehatan.setPromptText("Contoh: Sehat, sudah diperiksa");
    }

    GridPane tampilan() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Nama:"), 0, 0);
        grid.add(txtNama, 1, 0);
        grid.add(new Label("Jenis:"), 2, 0);
        grid.add(txtJenis, 3, 0);
        grid.add(new Label("Usia (bulan):"), 0, 1);
        grid.add(txtUsia, 1, 1);
        grid.add(new Label("Jenis kelamin:"), 2, 1);
        grid.add(cbKelamin, 3, 1);
        grid.add(new Label("Kesehatan:"), 0, 2);
        grid.add(txtKesehatan, 1, 2, 3, 1);
        javafx.scene.layout.ColumnConstraints c0 = new javafx.scene.layout.ColumnConstraints();
        javafx.scene.layout.ColumnConstraints c1 = new javafx.scene.layout.ColumnConstraints();
        javafx.scene.layout.ColumnConstraints c2 = new javafx.scene.layout.ColumnConstraints();
        javafx.scene.layout.ColumnConstraints c3 = new javafx.scene.layout.ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        c3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c0, c1, c2, c3);
        return grid;
    }

    String nama() {
        return txtNama.getText().trim();
    }

    String jenis() {
        return txtJenis.getText().trim();
    }

    String kelamin() {
        return cbKelamin.getValue();
    }

    String kesehatan() {
        return txtKesehatan.getText().trim();
    }

    /** Validasi: kolom kosong, lalu konversi angka dengan try-catch, lalu rentang nilai. */
    boolean valid() {
        String strUsia = txtUsia.getText().trim();
        if (nama().isEmpty()
                || jenis().isEmpty()
                || strUsia.isEmpty()
                || kelamin() == null
                || kesehatan().isEmpty()) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Seluruh kolom form wajib diisi!");
            return false;
        }
        try {
            usia = Integer.parseInt(strUsia);
        } catch (NumberFormatException ex) {
            tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Format",
                    "Usia harus berupa angka bulat (contoh: 8).");
            return false;
        }
        if (usia < 0) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Usia tidak boleh negatif.");
            return false;
        }
        return true;
    }

    DataHewan data() {
        return new DataHewan(nama(), jenis(), usia, kelamin(), kesehatan());
    }

    void isi(Animal a) {
        txtNama.setText(a.getNama());
        txtJenis.setText(a.getJenis());
        txtUsia.setText(String.valueOf(a.getUsia()));
        cbKelamin.setValue(a.getJenisKelamin());
        txtKesehatan.setText(a.getKondisiKesehatan());
    }

    void kosongkan() {
        txtNama.clear();
        txtJenis.clear();
        txtUsia.clear();
        cbKelamin.setValue(null);
        txtKesehatan.clear();
        txtNama.requestFocus();
    }
}

