/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pawhaven;

import com.mycompany.pawhaven.controller.PawHavenController;
import com.mycompany.pawhaven.model.PawHavenSystem;
import com.mycompany.pawhaven.view.AdminView;
import com.mycompany.pawhaven.view.AdopterView;
import com.mycompany.pawhaven.view.LoginView;
import com.mycompany.pawhaven.view.Tampilan;

import javafx.application.Application;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.io.UncheckedIOException;
import java.nio.file.Path;

/** Titik masuk JavaFX yang merangkai model, controller, dan tiga tampilan. */
public class PawHavenApp extends Application {

    /** Membuat aplikasi untuk siklus hidup JavaFX. */
    public PawHavenApp() {}

    /**
     * Membuka formulir masuk dan menyiapkan navigasi peran.
     *
     * @param stage jendela utama JavaFX
     */
    @Override
    public void start(Stage stage) {
        stage.setTitle("PawHaven - Smart Living");
        try {
            PawHavenSystem sistem = new PawHavenSystem();
            PawHavenController controller =
                    new PawHavenController(sistem, Path.of("data", "katalog.dat"));
            controller.navigasi(
                    peran -> {
                        switch (peran) {
                            case "Admin" ->
                                    new AdminView(stage, controller).tampilkanDashboardAdmin();
                            case "Adopter" ->
                                    new AdopterView(stage, controller).tampilkanDashboardAdopter();
                            default -> new LoginView(stage, controller).tampilkanLogin();
                        }
                    });
            controller.logout();
            stage.show();
        } catch (UncheckedIOException kejadian) {
            Tampilan.tampilkanAlert(
                    AlertType.ERROR, "Gagal membuka PawHaven", kejadian.getMessage());
        }
    }

    /**
     * Menjalankan aplikasi.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}
