/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.view;

import com.mycompany.pawhaven.controller.PawHavenController;
import com.mycompany.pawhaven.model.Adoption;
import com.mycompany.pawhaven.model.Animal;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.function.Function;

/** Pembuatan scene, tabel, dan dialog yang dipakai bersama oleh kedua peran. */
public abstract class Tampilan {

    static final String WARNA_UTAMA = "#008080";

    final Stage stage;

    final PawHavenController controller;

    Tampilan(Stage stage, PawHavenController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    void aksi(Runnable tindakan) {
        try {
            tindakan.run();
        } catch (IllegalArgumentException kejadian) {
            tampilkanAlert(AlertType.WARNING, "Periksa isian", kejadian.getMessage());
        } catch (java.io.UncheckedIOException kejadian) {
            tampilkanAlert(AlertType.ERROR, "Berkas PawHaven", kejadian.getMessage());
        }
    }

    void pasangScene(Region root, double lebar, double tinggi) {
        root.setStyle(root.getStyle() + "-fx-font-size: 13px;");
        stage.setScene(new Scene(root, lebar, tinggi));
        stage.centerOnScreen();
    }

    HBox buatHeader(String teks) {
        Label lbl = new Label("PawHaven   |   " + teks);
        lbl.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(
                kejadian -> {
                    if (konfirmasi("Logout", "Yakin ingin keluar?")) {
                        controller.logout();
                    }
                });
        HBox header = new HBox(10, lbl, pengisi, btnLogout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 16, 12, 16));
        header.setStyle("-fx-background-color: " + WARNA_UTAMA + ";");
        return header;
    }

    <T> TableColumn<T, String> kolom(String judul, double lebar, Function<T, String> isi) {
        TableColumn<T, String> k = new TableColumn<>(judul);
        k.setCellValueFactory(d -> new SimpleStringProperty(isi.apply(d.getValue())));
        k.setPrefWidth(lebar);
        return k;
    }

    TableView<Animal> buatTabelHewan(boolean denganStatus) {
        TableView<Animal> tbl = new TableView<>();
        tbl.setPlaceholder(new Label("Belum ada data hewan."));
        tbl.getColumns().add(this.<Animal>kolom("ID", 50, a -> String.valueOf(a.getId())));
        tbl.getColumns().add(this.<Animal>kolom("Nama", 130, Animal::getNama));
        tbl.getColumns().add(this.<Animal>kolom("Jenis", 100, Animal::getJenis));
        tbl.getColumns()
                .add(this.<Animal>kolom("Usia (bln)", 90, a -> String.valueOf(a.getUsia())));
        tbl.getColumns().add(this.<Animal>kolom("Kelamin", 90, Animal::getJenisKelamin));
        tbl.getColumns()
                .add(this.<Animal>kolom("Kondisi Kesehatan", 230, Animal::getKondisiKesehatan));
        if (denganStatus) {
            tbl.getColumns().add(this.<Animal>kolom("Status", 100, Animal::getStatusAdopsi));
        }
        return tbl;
    }

    TableView<Adoption> buatTabelPengajuan() {
        TableView<Adoption> tbl = new TableView<>();
        tbl.setPlaceholder(new Label("Belum ada pengajuan adopsi."));
        tbl.getColumns().add(this.<Adoption>kolom("ID", 50, a -> String.valueOf(a.getId())));
        tbl.getColumns().add(this.<Adoption>kolom("Adopter", 140, a -> a.getAdopter().getNama()));
        tbl.getColumns()
                .add(
                        this.<Adoption>kolom(
                                "Hewan",
                                130,
                                a ->
                                        a.getAnimal().getNama()
                                                + " (ID "
                                                + a.getAnimal().getId()
                                                + ")"));
        tbl.getColumns().add(this.<Adoption>kolom("Alamat", 200, Adoption::getAlamat));
        tbl.getColumns().add(this.<Adoption>kolom("Alasan", 280, Adoption::getAlasan));
        tbl.getColumns().add(this.<Adoption>kolom("Status", 100, Adoption::getStatus));
        return tbl;
    }

    /**
     * Menampilkan dialog pesan JavaFX.
     * @param tipe jenis pesan
     * @param judul judul dialog
     * @param pesan isi pesan
     */
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    /** Membuat kolom kedua GridPane melebar mengisi ruang. */
    static class ColumnConstraintsHelper {

        static void isiLebar(GridPane grid) {
            javafx.scene.layout.ColumnConstraints label =
                    new javafx.scene.layout.ColumnConstraints();
            javafx.scene.layout.ColumnConstraints isian =
                    new javafx.scene.layout.ColumnConstraints();
            isian.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().addAll(label, isian);
        }
    }
}

