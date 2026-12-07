/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven.view;

import com.mycompany.pawhaven.controller.PawHavenController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Komponen JavaFX untuk form masuk. */
public final class LoginView extends Tampilan {

    /**
     * Membuat tampilan yang memakai jendela utama dan pengendali bersama.
     * @param stage jendela JavaFX
     * @param controller pengendali aksi pengguna
     */
    public LoginView(Stage stage, PawHavenController controller) {
        super(stage, controller);
    }

    /**
     * Menampilkan halaman login dan akses registrasi.
     */
    public void tampilkanLogin() {
        Label lblJudul = new Label("PawHaven");
        lblJudul.setStyle(
                "-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + WARNA_UTAMA + ";");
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
        btnLogin.setStyle(
                "-fx-background-color: "
                        + WARNA_UTAMA
                        + "; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnDaftar = new Button("Daftar akun adopter");
        btnDaftar.setMaxWidth(Double.MAX_VALUE);
        btnDaftar.setOnAction(kejadian -> bukaFormDaftar());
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
        grid.add(btnDaftar, 1, 4);
        btnLogin.setOnAction(
                kejadian ->
                        aksi(
                                () ->
                                        controller.login(
                                                cbPeran.getValue(),
                                                txtUsername.getText().trim(),
                                                txtPassword.getText())));
        VBox root = new VBox(10, lblJudul, lblSub, grid);
        VBox.setMargin(grid, new Insets(14, 0, 0, 0));
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        pasangScene(root, 420, 400);
    }

    private void bukaFormDaftar() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Daftar akun adopter");
        TextField nama = new TextField();
        nama.setPromptText("Nama lengkap");
        TextField username = new TextField();
        username.setPromptText("Username");
        TextField telepon = new TextField();
        telepon.setPromptText("Nomor telepon");
        PasswordField password = new PasswordField();
        password.setPromptText("Password (minimal 6 karakter)");
        PasswordField ulangi = new PasswordField();
        ulangi.setPromptText("Ulangi password");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Nama"), nama);
        form.addRow(1, new Label("Username"), username);
        form.addRow(2, new Label("Nomor telepon"), telepon);
        form.addRow(3, new Label("Password"), password);
        form.addRow(4, new Label("Ulangi password"), ulangi);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait()
                .ifPresent(
                        hasil -> {
                            if (hasil != ButtonType.OK) {
                                return;
                            }
                            if (!password.getText().equals(ulangi.getText())) {
                                tampilkanAlert(
                                        AlertType.WARNING,
                                        "Password tidak cocok",
                                        "Ulangi password dengan benar.");
                                return;
                            }
                            aksi(
                                    () -> {
                                        controller.daftar(
                                                username.getText(),
                                                password.getText(),
                                                nama.getText(),
                                                telepon.getText());
                                        tampilkanAlert(
                                                AlertType.INFORMATION,
                                                "Akun berhasil dibuat",
                                                "Silakan login menggunakan akun baru.");
                                    });
                        });
    }
}
