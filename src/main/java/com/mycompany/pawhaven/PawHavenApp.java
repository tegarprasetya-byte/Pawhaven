package com.mycompany.pawhaven;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.function.Function;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;


public class PawHavenApp extends Application {

    private static final String WARNA_UTAMA = "#2E7D6B";
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Stage stage;
    private final PawHavenSystem sistem = new PawHavenSystem();
    private final Admin adminDemo =
            new Admin("admin", "admin123", "Administrator PawHaven");
    private final Adopter adopterDemo =
            new Adopter("adopter", "user123", "Pengguna Demo", "081234567890");

    // Kontrol yang perlu di-refresh dari tab lain
    private TableView<Animal> tblHewanAdmin;
    private TableView<Adoption> tblPengajuanAdmin;
    private TableView<CareRecord> tblPerawatan;
    private ComboBox<Animal> cbHewanPerawatan;
    private TableView<Animal> tblKatalog;
    private TableView<Adoption> tblStatusSaya;
    private TextField txtCari;

    // ==================== STAGE & SCENE ====================

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("PawHaven - Smart Living");
        tampilkanLogin();
        stage.show();
    }

    private void pasangScene(Region root, double lebar, double tinggi) {
        root.setStyle(root.getStyle() + "-fx-font-size: 13px;");
        stage.setScene(new Scene(root, lebar, tinggi));
        stage.centerOnScreen();
    }

    // ==================== HALAMAN LOGIN ====================

    void tampilkanLogin() {
        Label lblJudul = new Label("PawHaven");
        lblJudul.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: "
                + WARNA_UTAMA + ";");
        Label lblSub = new Label("Aplikasi Pengelolaan Adopsi Hewan Terlantar");

        ComboBox<String> cbPeran = new ComboBox<>();
        cbPeran.getItems().addAll("Admin", "Adopter");
        cbPeran.setValue("Adopter");
        cbPeran.setMaxWidth(Double.MAX_VALUE);

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password");

        Button btnLogin = new Button("Login");
        btnLogin.setDefaultButton(true);
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle("-fx-background-color: " + WARNA_UTAMA
                + "; -fx-text-fill: white; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Login sebagai:"), 0, 0);
        grid.add(cbPeran, 1, 0);
        grid.add(new Label("Username:"), 0, 1);
        grid.add(txtUsername, 1, 1);
        grid.add(new Label("Password:"), 0, 2);
        grid.add(txtPassword, 1, 2);
        grid.add(btnLogin, 1, 3);

        btnLogin.setOnAction(e -> prosesLogin(cbPeran.getValue(),
                txtUsername.getText().trim(), txtPassword.getText()));

        VBox root = new VBox(10, lblJudul, lblSub, grid);
        VBox.setMargin(grid, new Insets(14, 0, 0, 0));
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        pasangScene(root, 420, 360);
    }

    private void prosesLogin(String peran, String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            tampilkanAlert(AlertType.WARNING, "Peringatan",
                    "Username dan password wajib diisi!");
            return;
        }

        if ("Admin".equals(peran)) {
            if (adminDemo.login(username, password)) {
                tampilkanDashboardAdmin();
            } else {
                tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau password Admin salah.");
            }
        } else {
            if (adopterDemo.login(username, password)) {
                tampilkanDashboardAdopter();
            } else {
                tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau password Adopter salah.");
            }
        }
    }

    private HBox buatHeader(String teks) {
        Label lbl = new Label("PawHaven   |   " + teks);
        lbl.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> {
            if (konfirmasi("Logout", "Yakin ingin keluar?")) {
                tampilkanLogin();
            }
        });
        HBox header = new HBox(10, lbl, pengisi, btnLogout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 16, 12, 16));
        header.setStyle("-fx-background-color: " + WARNA_UTAMA + ";");
        return header;
    }

    // ==================== DASHBOARD ADMIN ====================

    void tampilkanDashboardAdmin() {
        TabPane tabs = new TabPane(tabDataHewan(), tabPengajuanAdmin(), tabPerawatan());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(buatHeader("Admin: " + adminDemo.getNama()));
        root.setCenter(tabs);
        pasangScene(root, 1000, 660);
    }

    // ---------- Tab 1: Data Hewan (Create, Read, Update, Delete) ----------

    private Tab tabDataHewan() {
        tblHewanAdmin = buatTabelHewan(true);
        FormHewan form = new FormHewan();

        // Event: pilih baris tabel -> isi form
        tblHewanAdmin.getSelectionModel().selectedItemProperty().addListener(
                (obs, lama, baru) -> {
                    if (baru != null) form.isi(baru);
                });

        Button btnTambah = new Button("Tambah");
        Button btnUbah = new Button("Ubah yang Dipilih");
        Button btnHapus = new Button("Hapus yang Dipilih");
        Button btnReset = new Button("Reset Form");

        btnTambah.setOnAction(e -> {
            if (!form.valid()) return;
            sistem.tambahHewan(form.nama(), form.jenis(), form.usia,
                    form.kelamin(), form.kesehatan());
            refreshSemua();
            form.kosongkan();
            tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Data hewan berhasil ditambahkan.");
        });

        btnUbah.setOnAction(e -> {
            Animal terpilih = tblHewanAdmin.getSelectionModel().getSelectedItem();
            if (terpilih == null) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Pilih dulu hewan yang akan diubah dari tabel.");
                return;
            }
            if (!form.valid()) return;
            terpilih.setNama(form.nama());
            terpilih.setJenis(form.jenis());
            terpilih.setUsia(form.usia);
            terpilih.setJenisKelamin(form.kelamin());
            terpilih.setKondisiKesehatan(form.kesehatan());
            refreshSemua();
            form.kosongkan();
            tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Data hewan berhasil diperbarui.");
        });

        btnHapus.setOnAction(e -> {
            Animal terpilih = tblHewanAdmin.getSelectionModel().getSelectedItem();
            if (terpilih == null) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Pilih dulu hewan yang akan dihapus dari tabel.");
                return;
            }
            if (sistem.adaPengajuanMenunggu(terpilih.getId())) {
                tampilkanAlert(AlertType.WARNING, "Tidak Dapat Dihapus",
                        terpilih.getNama() + " masih memiliki pengajuan adopsi yang menunggu.");
                return;
            }
            if (!konfirmasi("Konfirmasi Hapus",
                    "Hapus data " + terpilih.getNama() + "?")) {
                return;
            }
            if (sistem.hapusHewan(terpilih.getId())) {
                refreshSemua();
                form.kosongkan();
                tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                        "Data hewan berhasil dihapus.");
            } else {
                tampilkanAlert(AlertType.ERROR, "Gagal", "Data hewan gagal dihapus.");
            }
        });

        btnReset.setOnAction(e -> {
            form.kosongkan();
            tblHewanAdmin.getSelectionModel().clearSelection();
        });

        HBox tombol = new HBox(10, btnTambah, btnUbah, btnHapus, btnReset);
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
        btnSetujui.setOnAction(e -> prosesPengajuanTerpilih("setuju"));
        btnTolak.setOnAction(e -> prosesPengajuanTerpilih("tolak"));

        VBox isi = new VBox(12, tblPengajuanAdmin, new HBox(10, btnSetujui, btnTolak));
        isi.setPadding(new Insets(16));
        VBox.setVgrow(tblPengajuanAdmin, Priority.ALWAYS);

        refreshSemua();
        return new Tab("Pengajuan Adopsi", isi);
    }

    private void prosesPengajuanTerpilih(String keputusan) {
        Adoption terpilih = tblPengajuanAdmin.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            tampilkanAlert(AlertType.WARNING, "Peringatan",
                    "Pilih dulu pengajuan dari tabel.");
            return;
        }
        if (!terpilih.getStatus().equals("Menunggu")) {
            tampilkanAlert(AlertType.WARNING, "Peringatan",
                    "Pengajuan ini sudah diproses.");
            return;
        }

        String kataKerja = keputusan.equals("setuju") ? "Setujui" : "Tolak";
        if (!konfirmasi("Konfirmasi", kataKerja + " pengajuan adopsi "
                + terpilih.getAnimal().getNama() + " oleh "
                + terpilih.getAdopter().getNama() + "?")) {
            return;
        }

        if (sistem.prosesAdopsi(terpilih.getId(), keputusan)) {
            refreshSemua();
            tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Pengajuan berhasil diproses. Status: " + terpilih.getStatus());
        } else {
            tampilkanAlert(AlertType.ERROR, "Gagal", "Pengajuan gagal diproses.");
        }
    }

    // ---------- Tab 3: Perawatan ----------

    private Tab tabPerawatan() {
        tblPerawatan = new TableView<>();
        tblPerawatan.setPlaceholder(new Label("Belum ada catatan perawatan."));
        tblPerawatan.getColumns().add(this.<CareRecord>kolom("ID", 50,
                c -> String.valueOf(c.getId())));
        tblPerawatan.getColumns().add(this.<CareRecord>kolom("Hewan", 160,
                c -> c.getAnimal().getNama() + " (ID " + c.getAnimal().getId() + ")"));
        tblPerawatan.getColumns().add(this.<CareRecord>kolom("Jenis", 170,
                CareRecord::getJenisPerawatan));
        tblPerawatan.getColumns().add(this.<CareRecord>kolom("Tanggal", 110,
                CareRecord::getTanggal));
        tblPerawatan.getColumns().add(this.<CareRecord>kolom("Keterangan", 330,
                CareRecord::getKeterangan));

        cbHewanPerawatan = new ComboBox<>();
        cbHewanPerawatan.setPromptText("Pilih hewan");
        cbHewanPerawatan.setMaxWidth(Double.MAX_VALUE);
        cbHewanPerawatan.setConverter(new StringConverter<>() {
            @Override
            public String toString(Animal a) {
                return a == null ? "" : a.getId() + " - " + a.getNama() + " (" + a.getJenis() + ")";
            }

            @Override
            public Animal fromString(String s) {
                return null;
            }
        });

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Pemberian makan", "Vaksinasi",
                "Pemberian obat", "Pemeriksaan kesehatan");
        cbJenis.setPromptText("Pilih jenis perawatan");
        cbJenis.setMaxWidth(Double.MAX_VALUE);

        TextField txtTanggal = new TextField(LocalDate.now().format(FORMAT_TANGGAL));
        txtTanggal.setPromptText("dd-MM-yyyy, contoh 18-11-2026");
        TextField txtKeterangan = new TextField();
        txtKeterangan.setPromptText("Keterangan perawatan");

        Button btnSimpan = new Button("Simpan Catatan");
        btnSimpan.setOnAction(e -> {
            Animal hewan = cbHewanPerawatan.getValue();
            String jenis = cbJenis.getValue();
            String tanggal = txtTanggal.getText().trim();
            String keterangan = txtKeterangan.getText().trim();

            if (hewan == null || jenis == null || tanggal.isEmpty() || keterangan.isEmpty()) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Seluruh kolom form wajib diisi!");
                return;
            }
            try {
                LocalDate.parse(tanggal, FORMAT_TANGGAL);
            } catch (DateTimeParseException ex) {
                tampilkanAlert(AlertType.ERROR, "Kesalahan Format",
                        "Tanggal tidak valid! Gunakan format dd-MM-yyyy (contoh: 18-11-2026).");
                return;
            }

            sistem.tambahPerawatan(hewan, jenis, tanggal, keterangan);
            refreshSemua();
            txtKeterangan.clear();
            tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Catatan perawatan berhasil disimpan.");
        });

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

    // ==================== DASHBOARD ADOPTER ====================

    void tampilkanDashboardAdopter() {
        TabPane tabs = new TabPane(tabKatalog(), tabStatusSaya());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(buatHeader("Adopter: " + adopterDemo.getNama()));
        root.setCenter(tabs);
        pasangScene(root, 980, 660);
    }

    private Tab tabKatalog() {
        tblKatalog = buatTabelHewan(false);

        txtCari = new TextField();
        txtCari.setPromptText("Cari nama hewan");
        Button btnCari = new Button("Cari");
        Button btnSemua = new Button("Tampilkan Semua");
        btnCari.setOnAction(e -> refreshSemua());
        txtCari.setOnAction(e -> refreshSemua());
        btnSemua.setOnAction(e -> {
            txtCari.clear();
            refreshSemua();
        });
        HBox barisCari = new HBox(10, txtCari, btnCari, btnSemua);
        HBox.setHgrow(txtCari, Priority.ALWAYS);

        Button btnDetail = new Button("Lihat Detail");
        btnDetail.setOnAction(e -> {
            Animal terpilih = tblKatalog.getSelectionModel().getSelectedItem();
            if (terpilih == null) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Pilih dulu hewan dari katalog.");
                return;
            }
            tampilkanAlert(AlertType.INFORMATION, "Detail Hewan",
                    "ID                : " + terpilih.getId() + "\n"
                    + "Nama              : " + terpilih.getNama() + "\n"
                    + "Jenis             : " + terpilih.getJenis() + "\n"
                    + "Usia              : " + terpilih.getUsia() + " bulan\n"
                    + "Jenis Kelamin     : " + terpilih.getJenisKelamin() + "\n"
                    + "Kondisi Kesehatan : " + terpilih.getKondisiKesehatan() + "\n"
                    + "Status Adopsi     : " + terpilih.getStatusAdopsi());
        });

        TextField txtAlamat = new TextField();
        txtAlamat.setPromptText("Alamat tempat tinggal");
        TextArea txtAlasan = new TextArea();
        txtAlasan.setPromptText("Alasan ingin mengadopsi");
        txtAlasan.setPrefRowCount(3);
        txtAlasan.setWrapText(true);

        Button btnAjukan = new Button("Ajukan Adopsi");
        btnAjukan.setStyle("-fx-background-color: " + WARNA_UTAMA
                + "; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAjukan.setOnAction(e -> {
            Animal terpilih = tblKatalog.getSelectionModel().getSelectedItem();
            String alamat = txtAlamat.getText().trim();
            String alasan = txtAlasan.getText().trim();

            if (terpilih == null) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Pilih dulu hewan yang ingin diadopsi dari katalog.");
                return;
            }
            if (alamat.isEmpty() || alasan.isEmpty()) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Alamat dan alasan wajib diisi!");
                return;
            }
            if (sistem.adaPengajuanMenunggu(terpilih.getId())) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        terpilih.getNama() + " sedang memiliki pengajuan adopsi lain "
                        + "yang menunggu diproses.");
                return;
            }

            if (sistem.ajukanAdopsi(terpilih, adopterDemo, alamat, alasan)) {
                refreshSemua();
                txtAlamat.clear();
                txtAlasan.clear();
                tampilkanAlert(AlertType.INFORMATION, "Pengajuan Terkirim",
                        "Pengajuan adopsi " + terpilih.getNama()
                        + " berhasil dikirim.\nPantau statusnya di tab Status Pengajuan.");
            } else {
                tampilkanAlert(AlertType.ERROR, "Gagal", "Pengajuan gagal dikirim.");
            }
        });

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

    // ==================== TABEL & REFRESH ====================

    private <T> TableColumn<T, String> kolom(String judul, double lebar, Function<T, String> isi) {
        TableColumn<T, String> k = new TableColumn<>(judul);
        k.setCellValueFactory(d -> new SimpleStringProperty(isi.apply(d.getValue())));
        k.setPrefWidth(lebar);
        return k;
    }

    private TableView<Animal> buatTabelHewan(boolean denganStatus) {
        TableView<Animal> tbl = new TableView<>();
        tbl.setPlaceholder(new Label("Belum ada data hewan."));
        tbl.getColumns().add(this.<Animal>kolom("ID", 50, a -> String.valueOf(a.getId())));
        tbl.getColumns().add(this.<Animal>kolom("Nama", 130, Animal::getNama));
        tbl.getColumns().add(this.<Animal>kolom("Jenis", 100, Animal::getJenis));
        tbl.getColumns().add(this.<Animal>kolom("Usia (bln)", 90, a -> String.valueOf(a.getUsia())));
        tbl.getColumns().add(this.<Animal>kolom("Kelamin", 90, Animal::getJenisKelamin));
        tbl.getColumns().add(this.<Animal>kolom("Kondisi Kesehatan", 230, Animal::getKondisiKesehatan));
        if (denganStatus) {
            tbl.getColumns().add(this.<Animal>kolom("Status", 100, Animal::getStatusAdopsi));
        }
        return tbl;
    }

    private TableView<Adoption> buatTabelPengajuan() {
        TableView<Adoption> tbl = new TableView<>();
        tbl.setPlaceholder(new Label("Belum ada pengajuan adopsi."));
        tbl.getColumns().add(this.<Adoption>kolom("ID", 50, a -> String.valueOf(a.getId())));
        tbl.getColumns().add(this.<Adoption>kolom("Adopter", 140, a -> a.getAdopter().getNama()));
        tbl.getColumns().add(this.<Adoption>kolom("Hewan", 130,
                a -> a.getAnimal().getNama() + " (ID " + a.getAnimal().getId() + ")"));
        tbl.getColumns().add(this.<Adoption>kolom("Alamat", 200, Adoption::getAlamat));
        tbl.getColumns().add(this.<Adoption>kolom("Alasan", 280, Adoption::getAlasan));
        tbl.getColumns().add(this.<Adoption>kolom("Status", 100, Adoption::getStatus));
        return tbl;
    }

    /** Memuat ulang semua tabel dari data di PawHavenSystem. */
    private void refreshSemua() {
        if (tblHewanAdmin != null) {
            tblHewanAdmin.setItems(FXCollections.observableArrayList(sistem.getDaftarHewan()));
        }
        if (tblPengajuanAdmin != null) {
            tblPengajuanAdmin.setItems(FXCollections.observableArrayList(sistem.getDaftarAdopsi()));
        }
        if (tblPerawatan != null) {
            tblPerawatan.setItems(FXCollections.observableArrayList(sistem.getDaftarPerawatan()));
        }
        if (cbHewanPerawatan != null) {
            cbHewanPerawatan.setItems(FXCollections.observableArrayList(sistem.getDaftarHewan()));
        }
        if (tblKatalog != null) {
            String kunci = (txtCari == null) ? "" : txtCari.getText().trim().toLowerCase();
            tblKatalog.setItems(FXCollections.observableArrayList(
                    sistem.getDaftarHewan().stream()
                            .filter(a -> a.getStatusAdopsi().equals("Tersedia")
                                    && a.getNama().toLowerCase().contains(kunci))
                            .toList()));
        }
        if (tblStatusSaya != null) {
            tblStatusSaya.setItems(FXCollections.observableArrayList(
                    sistem.getDaftarAdopsi().stream()
                            .filter(a -> a.getAdopter().getUsername()
                                    .equals(adopterDemo.getUsername()))
                            .toList()));
        }
    }

    // ==================== ALERT / DIALOG ====================

    static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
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

    // ==================== FORM DATA HEWAN ====================

    /** Form input hewan beserta validasinya, dipakai oleh tombol Tambah dan Ubah. */
    private static class FormHewan {
        private final TextField txtNama = new TextField();
        private final TextField txtJenis = new TextField();
        private final TextField txtUsia = new TextField();
        private final ComboBox<String> cbKelamin = new ComboBox<>();
        private final TextField txtKesehatan = new TextField();
        int usia; // hasil konversi dari txtUsia setelah valid() berhasil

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

        String nama() { return txtNama.getText().trim(); }
        String jenis() { return txtJenis.getText().trim(); }
        String kelamin() { return cbKelamin.getValue(); }
        String kesehatan() { return txtKesehatan.getText().trim(); }

        /** Validasi: kolom kosong, lalu konversi angka dengan try-catch, lalu rentang nilai. */
        boolean valid() {
            String strUsia = txtUsia.getText().trim();
            if (nama().isEmpty() || jenis().isEmpty() || strUsia.isEmpty()
                    || kelamin() == null || kesehatan().isEmpty()) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Seluruh kolom form wajib diisi!");
                return false;
            }
            try {
                usia = Integer.parseInt(strUsia);
            } catch (NumberFormatException ex) {
                tampilkanAlert(AlertType.ERROR, "Kesalahan Format",
                        "Usia harus berupa angka bulat (contoh: 8).");
                return false;
            }
            if (usia < 0) {
                tampilkanAlert(AlertType.WARNING, "Peringatan",
                        "Usia tidak boleh negatif.");
                return false;
            }
            return true;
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

    /** Membuat kolom kedua GridPane melebar mengisi ruang. */
    private static class ColumnConstraintsHelper {
        static void isiLebar(GridPane grid) {
            javafx.scene.layout.ColumnConstraints label = new javafx.scene.layout.ColumnConstraints();
            javafx.scene.layout.ColumnConstraints isian = new javafx.scene.layout.ColumnConstraints();
            isian.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().addAll(label, isian);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
