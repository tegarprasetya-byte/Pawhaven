/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.view;

import com.mycompany.pawhaven.controller.PawHavenController;
import com.mycompany.pawhaven.model.Adoption;
import com.mycompany.pawhaven.model.Animal;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Komponen JavaFX untuk katalog dan status pengajuan pengguna. */
public final class AdopterView extends Tampilan {

    private TableView<Animal> tblKatalog;

    private TableView<Adoption> tblStatusSaya;

    private TextField txtCari;

    /**
     * Membuat tampilan yang memakai jendela utama dan pengendali bersama.
     * @param stage jendela JavaFX
     * @param controller pengendali aksi pengguna
     */
    public AdopterView(Stage stage, PawHavenController controller) {
        super(stage, controller);
    }

    /**
     * Menampilkan katalog dan riwayat adopter.
     */
    public void tampilkanDashboardAdopter() {
        TabPane tabs = new TabPane(tabKatalog(), tabStatusSaya());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane root = new BorderPane();
        root.setTop(buatHeader("Adopter: " + controller.namaPengguna()));
        root.setCenter(tabs);
        pasangScene(root, 980, 660);
    }

    private Tab tabKatalog() {
        tblKatalog = buatTabelHewan(false);
        txtCari = new TextField();
        txtCari.setPromptText("Cari nama hewan");
        Button btnCari = new Button("Cari");
        Button btnSemua = new Button("Tampilkan Semua");
        btnCari.setOnAction(kejadian -> refreshSemua());
        txtCari.setOnAction(kejadian -> refreshSemua());
        btnSemua.setOnAction(
                kejadian -> {
                    txtCari.clear();
                    refreshSemua();
                });
        HBox barisCari = new HBox(10, txtCari, btnCari, btnSemua);
        HBox.setHgrow(txtCari, Priority.ALWAYS);
        Button btnDetail = new Button("Lihat Detail");
        btnDetail.setOnAction(kejadian -> lihatDetail());
        TextField txtAlamat = new TextField();
        txtAlamat.setPromptText("Alamat tempat tinggal");
        TextArea txtAlasan = new TextArea();
        txtAlasan.setPromptText("Alasan ingin mengadopsi");
        txtAlasan.setPrefRowCount(3);
        txtAlasan.setWrapText(true);
        Button btnAjukan = new Button("Ajukan Adopsi");
        btnAjukan.setStyle(
                "-fx-background-color: "
                        + WARNA_UTAMA
                        + "; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAjukan.setOnAction(kejadian -> aksi(() -> kirimFormulir(txtAlamat, txtAlasan)));
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        ColumnConstraintsHelper.isiLebar(form);
        form.add(new Label("Alamat:"), 0, 0);
        form.add(txtAlamat, 1, 0);
        form.add(new Label("Alasan:"), 0, 1);
        form.add(txtAlasan, 1, 1);
        form.add(new HBox(10, btnAjukan, btnDetail), 1, 2);
        Label lblForm = new Label("Form Pengajuan Adopsi (pilih hewan dari tabel di atas)");
        lblForm.setStyle("-fx-font-weight: bold;");
        VBox isi = new VBox(12, barisCari, tblKatalog, lblForm, form);
        isi.setPadding(new Insets(16));
        VBox.setVgrow(tblKatalog, Priority.ALWAYS);
        refreshSemua();
        return new Tab("Katalog Hewan", isi);
    }

    private Tab tabStatusSaya() {
        tblStatusSaya = buatTabelPengajuan();
        VBox isi = new VBox(12, tblStatusSaya);
        isi.setPadding(new Insets(16));
        VBox.setVgrow(tblStatusSaya, Priority.ALWAYS);
        refreshSemua();
        return new Tab("Status Pengajuan", isi);
    }

    private void refreshSemua() {
        if (tblKatalog != null) {
            tblKatalog.setItems(
                    FXCollections.observableArrayList(controller.katalog(txtCari.getText())));
        }
        if (tblStatusSaya != null) {
            tblStatusSaya.setItems(FXCollections.observableArrayList(controller.statusSaya()));
        }
    }

    private void kirimFormulir(TextField txtAlamat, TextArea txtAlasan) {
        Animal terpilih = tblKatalog.getSelectionModel().getSelectedItem();
        String alamat = txtAlamat.getText().trim();
        String alasan = txtAlasan.getText().trim();
        if (terpilih == null) {
            tampilkanAlert(
                    AlertType.WARNING,
                    "Peringatan",
                    "Pilih dulu hewan yang ingin diadopsi dari katalog.");
            return;
        }
        if (controller.ajukan(terpilih, alamat, alasan)) {
            refreshSemua();
            txtAlamat.clear();
            txtAlasan.clear();
            tampilkanAlert(
                    AlertType.INFORMATION,
                    "Pengajuan Terkirim",
                    "Pengajuan adopsi "
                            + terpilih.getNama()
                            + " berhasil dikirim.\nPantau statusnya di tab Status Pengajuan.");
        } else {
            tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal",
                    "Hewan sudah diadopsi atau memiliki pengajuan yang masih menunggu.");
        }
    }

    private void lihatDetail() {
        Animal terpilih = tblKatalog.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih dulu hewan dari katalog.");
            return;
        }
        tampilkanAlert(
                AlertType.INFORMATION,
                "Detail Hewan",
                "ID                : "
                        + terpilih.getId()
                        + "\n"
                        + "Nama              : "
                        + terpilih.getNama()
                        + "\n"
                        + "Jenis             : "
                        + terpilih.getJenis()
                        + "\n"
                        + "Usia              : "
                        + terpilih.getUsia()
                        + " bulan\n"
                        + "Jenis Kelamin     : "
                        + terpilih.getJenisKelamin()
                        + "\n"
                        + "Kondisi Kesehatan : "
                        + terpilih.getKondisiKesehatan()
                        + "\n"
                        + "Status Adopsi     : "
                        + terpilih.getStatusAdopsi());
    }
}
