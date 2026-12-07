package com.mycompany.rentalps;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public final class DialogHelper {

    private DialogHelper() {
    }

    public static void sukses(String pesan) {
        tampilkan(Alert.AlertType.INFORMATION, "Berhasil", pesan);
    }

    public static void peringatan(String pesan) {
        tampilkan(Alert.AlertType.WARNING, "Peringatan", pesan);
    }

    public static void error(String pesan) {
        tampilkan(Alert.AlertType.ERROR, "Kesalahan", pesan);
    }

    public static void info(String judul, String pesan) {
        tampilkan(Alert.AlertType.INFORMATION, judul, pesan);
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private static void tampilkan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
