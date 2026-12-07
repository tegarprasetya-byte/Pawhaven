/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.view;

import com.mycompany.pawhaven.controller.PawHavenController;
import com.mycompany.pawhaven.model.Adoption;
import com.mycompany.pawhaven.model.Animal;
import com.mycompany.pawhaven.model.CareRecord;
import com.mycompany.pawhaven.model.Validasi;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;

/** Komponen JavaFX untuk pengelolaan hewan, pengajuan, dan perawatan. */
public final class AdminView extends Tampilan {

    private TableView<Animal> tblHewanAdmin;

    private TableView<Adoption> tblPengajuanAdmin;

    private TableView<CareRecord> tblPerawatan;

    private ComboBox<Animal> cbHewanPerawatan;

    /**
     * Membuat tampilan yang memakai jendela utama dan pengendali bersama.
     * @param stage jendela JavaFX
     * @param controller pengendali aksi pengguna
     */
    public AdminView(Stage stage, PawHavenController controller) {
        super(stage, controller);
    }

    /**
     * Menampilkan dashboard dan tab admin.
     */
    public void tampilkanDashboardAdmin() {
        TabPane tabs = new TabPane(tabDataHewan(), tabPengajuanAdmin(), tabPerawatan());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane root = new BorderPane();
        root.setTop(buatHeader("Admin: " + controller.namaPengguna()));
        root.setCenter(tabs);
        pasangScene(root, 1000, 660);
    }

    // ---------- Tab 1: Data Hewan (Create, Read, Update, Delete) ----------
    private Tab tabDataHewan() {
        tblHewanAdmin = buatTabelHewan(true);
        FormHewan form = new FormHewan();
        // Event: pilih baris tabel -> isi form
        tblHewanAdmin
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, lama, baru) -> {
                            if (baru != null) {
                                form.isi(baru);
                            }
                        });
        Button btnTambah = new Button("Tambah");
        Button btnUbah = new Button("Ubah yang Dipilih");
        Button btnHapus = new Button("Hapus yang Dipilih");
        Button btnReset = new Button("Reset Form");
        btnTambah.setOnAction(kejadian -> aksi(() -> tambahDariForm(form)));
        btnUbah.setOnAction(kejadian -> aksi(() -> ubahTerpilih(form)));
        btnHapus.setOnAction(kejadian -> aksi(() -> hapusTerpilih(form)));
        btnReset.setOnAction(
                kejadian -> {
                    form.kosongkan();
                    tblHewanAdmin.getSelectionModel().clearSelection();
                });
        HBox tombol = new HBox(10, btnTambah, btnUbah, btnHapus, btnReset);
        Button btnArsip = new Button("Simpan salinan katalog");
        Button btnLihat = new Button("Lihat salinan katalog");
        btnArsip.setOnAction(
                kejadian ->
                        aksi(
                                () -> {
                                    controller.simpanArsip();
                                    tampilkanAlert(
                                            AlertType.INFORMATION,
                                            "Arsip katalog",
                                            "Salinan katalog tersimpan.");
                                }));
        btnLihat.setOnAction(kejadian -> aksi(this::lihatArsip));
        tombol.getChildren().addAll(btnArsip, btnLihat);
        Label lblForm = new Label("Form Data Hewan");
        lblForm.setStyle("-fx-font-weight: bold;");
        VBox isi = new VBox(12, tblHewanAdmin, lblForm, form.tampilan(), tombol);
        isi.setPadding(new Insets(16));
        VBox.setVgrow(tblHewanAdmin, Priority.ALWAYS);
        refreshSemua();
        return new Tab("Data Hewan", isi);
    }

    // ---------- Tab 2: Pengajuan Adopsi ----------
    private Tab tabPengajuanAdmin() {
        tblPengajuanAdmin = buatTabelPengajuan();
        Button btnSetujui = new Button("Setujui");
        Button btnTolak = new Button("Tolak");
        btnSetujui.setOnAction(kejadian -> aksi(() -> prosesPengajuanTerpilih("setuju")));
        btnTolak.setOnAction(kejadian -> aksi(() -> prosesPengajuanTerpilih("tolak")));
        VBox isi = new VBox(12, tblPengajuanAdmin, new HBox(10, btnSetujui, btnTolak));
        isi.setPadding(new Insets(16));
        VBox.setVgrow(tblPengajuanAdmin, Priority.ALWAYS);
        refreshSemua();
        return new Tab("Pengajuan Adopsi", isi);
    }

    private void prosesPengajuanTerpilih(String keputusan) {
        Adoption terpilih = tblPengajuanAdmin.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih dulu pengajuan dari tabel.");
            return;
        }
        String kataKerja = keputusan.equals("setuju") ? "Setujui" : "Tolak";
        if (!konfirmasi(
                "Konfirmasi",
                kataKerja
                        + " pengajuan adopsi "
                        + terpilih.getAnimal().getNama()
                        + " oleh "
                        + terpilih.getAdopter().getNama()
                        + "?")) {
            return;
        }
        if (controller.proses(terpilih, keputusan)) {
            refreshSemua();
            tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Pengajuan berhasil diproses. Status: " + terpilih.getStatus());
        } else {
            tampilkanAlert(AlertType.ERROR, "Gagal", "Pengajuan gagal diproses.");
        }
    }

    // ---------- Tab 3: Perawatan ----------
    private Tab tabPerawatan() {
        siapkanTabelPerawatan();
        siapkanPilihanHewanPerawatan();
        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems()
                .addAll("Pemberian makan", "Vaksinasi", "Pemberian obat", "Pemeriksaan kesehatan");
        cbJenis.setPromptText("Pilih jenis perawatan");
        cbJenis.setMaxWidth(Double.MAX_VALUE);
        TextField txtTanggal = new TextField(LocalDate.now().format(Validasi.TANGGAL));
        txtTanggal.setPromptText("dd-MM-yyyy, contoh 18-11-2026");
        TextField txtKeterangan = new TextField();
        txtKeterangan.setPromptText("Keterangan perawatan");
        Button btnSimpan = new Button("Simpan Catatan");
        btnSimpan.setOnAction(
                kejadian -> aksi(() -> simpanCatatan(cbJenis, txtTanggal, txtKeterangan)));
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        ColumnConstraintsHelper.isiLebar(grid);
        grid.add(new Label("Hewan:"), 0, 0);
        grid.add(cbHewanPerawatan, 1, 0);
        grid.add(new Label("Jenis perawatan:"), 0, 1);
        grid.add(cbJenis, 1, 1);
        grid.add(new Label("Tanggal:"), 0, 2);
        grid.add(txtTanggal, 1, 2);
        grid.add(new Label("Keterangan:"), 0, 3);
        grid.add(txtKeterangan, 1, 3);
        grid.add(btnSimpan, 1, 4);
        Label lblForm = new Label("Tambah Catatan Perawatan");
        lblForm.setStyle("-fx-font-weight: bold;");
        VBox isi = new VBox(12, tblPerawatan, lblForm, grid);
        isi.setPadding(new Insets(16));
        VBox.setVgrow(tblPerawatan, Priority.ALWAYS);
        refreshSemua();
        return new Tab("Perawatan", isi);
    }

    private void siapkanPilihanHewanPerawatan() {
        cbHewanPerawatan = new ComboBox<>();
        cbHewanPerawatan.setPromptText("Pilih hewan");
        cbHewanPerawatan.setMaxWidth(Double.MAX_VALUE);
        cbHewanPerawatan.setConverter(
                new StringConverter<>() {

                    /**
                     * Membuat label untuk pilihan hewan.
                     *
                     * @param a hewan yang sedang ditampilkan
                     * @return ID, nama, dan jenis hewan atau teks kosong
                     */
                    @Override
                    public String toString(Animal a) {
                        return a == null
                                ? ""
                                : a.getId() + " - " + a.getNama() + " (" + a.getJenis() + ")";
                    }

                    /**
                     * Memenuhi kontrak konverter untuk kotak pilihan yang hanya dapat dipilih.
                     *
                     * @param s teks di dalam kotak pilihan
                     * @return null karena pilihan diambil dari daftar objek
                     */
                    @Override
                    public Animal fromString(String s) {
                        return null;
                    }
                });
    }

    private void lihatArsip() {
        TableView<Animal> tabel = buatTabelHewan(true);
        tabel.setItems(FXCollections.observableArrayList(controller.bacaArsip()));
        javafx.scene.control.Dialog<Void> dialog = new javafx.scene.control.Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Salinan katalog");
        dialog.getDialogPane().setContent(tabel);
        dialog.getDialogPane().setPrefWidth(900);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void refreshSemua() {
        var hewan = FXCollections.observableArrayList(controller.hewan());
        if (tblHewanAdmin != null) {
            tblHewanAdmin.setItems(hewan);
            tblHewanAdmin.refresh();
        }
        if (cbHewanPerawatan != null) {
            cbHewanPerawatan.setItems(hewan);
        }
        if (tblPengajuanAdmin != null) {
            tblPengajuanAdmin.setItems(FXCollections.observableArrayList(controller.pengajuan()));
            // Objek pengajuan berubah di tempat, sehingga sel perlu membaca ulang nilainya.
            tblPengajuanAdmin.refresh();
        }
        if (tblPerawatan != null) {
            tblPerawatan.setItems(FXCollections.observableArrayList(controller.perawatan()));
            tblPerawatan.refresh();
        }
    }

    private void hapusTerpilih(FormHewan form) {
        Animal terpilih = tblHewanAdmin.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            tampilkanAlert(
                    AlertType.WARNING,
                    "Peringatan",
                    "Pilih dulu hewan yang akan dihapus dari tabel.");
            return;
        }
        String kendala = controller.kendalaHapus(terpilih);
        if (kendala != null) {
            tampilkanAlert(AlertType.WARNING, "Tidak Dapat Dihapus", kendala);
            return;
        }
        if (!konfirmasi("Konfirmasi Hapus", "Hapus data " + terpilih.getNama() + "?")) {
            return;
        }
        if (controller.hapus(terpilih)) {
            refreshSemua();
            form.kosongkan();
            tampilkanAlert(AlertType.INFORMATION, "Berhasil", "Data hewan berhasil dihapus.");
        } else {
            tampilkanAlert(AlertType.ERROR, "Gagal", "Data hewan gagal dihapus.");
        }
    }

    private void ubahTerpilih(FormHewan form) {
        Animal terpilih = tblHewanAdmin.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            tampilkanAlert(
                    AlertType.WARNING,
                    "Peringatan",
                    "Pilih dulu hewan yang akan diubah dari tabel.");
            return;
        }
        if (!form.valid()) {
            return;
        }
        controller.ubah(terpilih, form.data());
        refreshSemua();
        form.kosongkan();
        tampilkanAlert(AlertType.INFORMATION, "Berhasil", "Data hewan berhasil diperbarui.");
    }

    private void tambahDariForm(FormHewan form) {
        if (!form.valid()) {
            return;
        }
        controller.tambah(form.data());
        refreshSemua();
        form.kosongkan();
        tampilkanAlert(AlertType.INFORMATION, "Berhasil", "Data hewan berhasil ditambahkan.");
    }

    private void simpanCatatan(
            ComboBox<String> cbJenis, TextField txtTanggal, TextField txtKeterangan) {
        Animal hewan = cbHewanPerawatan.getValue();
        String jenis = cbJenis.getValue();
        String tanggal = txtTanggal.getText().trim();
        String keterangan = txtKeterangan.getText().trim();
        controller.catat(hewan, jenis, tanggal, keterangan);
        refreshSemua();
        txtKeterangan.clear();
        tampilkanAlert(AlertType.INFORMATION, "Berhasil", "Catatan perawatan berhasil disimpan.");
    }

    private void siapkanTabelPerawatan() {
        tblPerawatan = new TableView<>();
        tblPerawatan.setPlaceholder(new Label("Belum ada catatan perawatan."));
        tblPerawatan
                .getColumns()
                .add(this.<CareRecord>kolom("ID", 50, c -> String.valueOf(c.getId())));
        tblPerawatan
                .getColumns()
                .add(
                        this.<CareRecord>kolom(
                                "Hewan",
                                160,
                                c ->
                                        c.getAnimal().getNama()
                                                + " (ID "
                                                + c.getAnimal().getId()
                                                + ")"));
        tblPerawatan
                .getColumns()
                .add(this.<CareRecord>kolom("Jenis", 170, CareRecord::getJenisPerawatan));
        tblPerawatan
                .getColumns()
                .add(this.<CareRecord>kolom("Tanggal", 110, CareRecord::getTanggal));
        tblPerawatan
                .getColumns()
                .add(this.<CareRecord>kolom("Keterangan", 330, CareRecord::getKeterangan));
    }
}

