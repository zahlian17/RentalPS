package com.mycompany.rentalps;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;

public class Launcher extends Application {

    private Stage stage;
    private SistemRentalPS sistem;

    private TextArea areaData;

    private TextField inputNama;
    private TextField inputDurasi;
    private TextField inputFitur;
    private ComboBox<String> pilihanPS;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        // Memuat data lama dari file jika tersedia.
        sistem = SistemRentalPS.muatDataDariFile();

        if (sistem == null) {
            sistem = new SistemRentalPS();
        }

        stage.setTitle("RentalPS - Sistem Rental PlayStation");
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.setResizable(true);

        tampilkanLogin();

        stage.show();
    }

    // ==============================
    // SCENE 1: HALAMAN LOGIN
    // ==============================

    private void tampilkanLogin() {

        Label judul = new Label("RENTAL PS");
        judul.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;"
        );

        Label keterangan = new Label(
            "Sistem Informasi Penyewaan PlayStation"
        );
        keterangan.setStyle("-fx-text-fill: #dddddd;");

        TextField username = new TextField();
        username.setPromptText("Masukkan username");
        username.setMaxWidth(250);

        PasswordField password = new PasswordField();
        password.setPromptText("Masukkan password");
        password.setMaxWidth(250);

        Label pesan = new Label();
        pesan.setStyle("-fx-text-fill: #ff7777;");

        Button tombolLogin = new Button("LOGIN");
        tombolLogin.setMaxWidth(250);
        tombolLogin.setStyle(
            "-fx-background-color: #2196F3;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;"
        );

        tombolLogin.setOnAction(event -> {

            String user = username.getText().trim();
            String pass = password.getText();

            if (user.equals("admin") && pass.equals("admin123")) {

                tampilkanDashboard();

            } else {

                pesan.setText(
                    "Username atau password salah!"
                );
            }
        });

        // Event KeyEvent: tombol Enter untuk login.
        password.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                tombolLogin.fire();
            }
        });

        VBox formLogin = new VBox(
            15,
            judul,
            keterangan,
            username,
            password,
            tombolLogin,
            pesan
        );

        formLogin.setAlignment(Pos.CENTER);
        formLogin.setPadding(new Insets(35));
        formLogin.setMaxWidth(400);

        VBox root = new VBox(formLogin);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #172554;");

        Scene sceneLogin = new Scene(root, 900, 600);

        stage.setScene(sceneLogin);
    }

    // ==============================
    // SCENE 2: DASHBOARD
    // ==============================

    private void tampilkanDashboard() {

        BorderPane root = new BorderPane();

        // Layout HBox: bagian atas.
        Label judul = new Label("DASHBOARD RENTAL PS");
        judul.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Button tombolLogout = new Button("Logout");

        HBox header = new HBox(20, judul, tombolLogout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #172554;");

        tombolLogout.setOnAction(event -> tampilkanLogin());

        root.setTop(header);

        // Layout VBox: bagian kiri.
        Label menuLabel = new Label("MENU");
        menuLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button tombolData = new Button("Data Rental");
        Button tombolTambah = new Button("Tambah Rental");
        Button tombolAnggota = new Button("Data Anggota");

        VBox menu = new VBox(
            15,
            menuLabel,
            tombolData,
            tombolTambah,
            tombolAnggota
        );

        menu.setPadding(new Insets(20));
        menu.setPrefWidth(190);
        menu.setStyle("-fx-background-color: #e2e8f0;");

        root.setLeft(menu);

        // Area tampilan data.
        areaData = new TextArea();
        areaData.setEditable(false);
        areaData.setWrapText(true);

        tampilkanDataRental();

        VBox konten = new VBox(
            15,
            new Label("Informasi Rental PlayStation"),
            areaData
        );

        konten.setPadding(new Insets(20));
        VBox.setVgrow(areaData, Priority.ALWAYS);

        root.setCenter(konten);

        // Event tombol menu.
        tombolData.setOnAction(event -> tampilkanDataRental());

        tombolTambah.setOnAction(event -> tampilkanFormTambah());

        tombolAnggota.setOnAction(event -> tampilkanDataAnggota());

        // Event MouseEvent: klik judul dashboard.
        judul.setOnMouseClicked(event -> tampilkanDataRental());

        Scene sceneDashboard = new Scene(root, 1000, 650);

        stage.setScene(sceneDashboard);
    }

    // ==============================
    // MENAMPILKAN DATA RENTAL
    // ==============================

    private void tampilkanDataRental() {

        ArrayList<RentalPSBase> daftar =
            sistem.getDaftarRental();

        StringBuilder hasil = new StringBuilder();

        hasil.append("DAFTAR DATA RENTAL\n");
        hasil.append("==============================\n\n");

        if (daftar.isEmpty()) {

            hasil.append("Belum ada data rental.");

        } else {

            for (RentalPSBase rental : daftar) {

                hasil.append("ID Rental: ")
                    .append(rental.getIdRental())
                    .append("\n");

                hasil.append("Nama Penyewa: ")
                    .append(rental.getNamaPenyewa())
                    .append("\n");

                hasil.append("Jenis PS: ")
                    .append(rental.getJenisPS())
                    .append("\n");

                hasil.append("Durasi: ")
                    .append(rental.getDurasiJam())
                    .append(" jam\n");

                hasil.append("Harga per Jam: Rp")
                    .append(rental.getHargaPerJam())
                    .append("\n");

                hasil.append("Total: Rp")
                    .append(rental.hitungTotal())
                    .append("\n");

                hasil.append("------------------------------\n");
            }
        }

        areaData.setText(hasil.toString());
    }

    // ==============================
    // FORM TAMBAH RENTAL
    // ==============================

    private void tampilkanFormTambah() {
        try {
            // Modul 14: form tambah rental dimuat dari file FXML.
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/mycompany/rentalps/DashboardView.fxml")
            );

            Parent halamanForm = loader.load();
            DashboardController controller = loader.getController();

            controller.setSistem(sistem);
            controller.setAksiSetelahSimpan(this::tampilkanDashboard);

            stage.setScene(new Scene(halamanForm, 900, 650));
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal Membuka Form");
            alert.setHeaderText("Form FXML tidak dapat dimuat");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    // PROSES SIMPAN RENTAL
    // ==============================

    private void simpanRental() {

        try {

            String nama = inputNama.getText().trim();
            int durasi = Integer.parseInt(
                inputDurasi.getText().trim()
            );

            String jenis = pilihanPS.getValue();
            String fitur = inputFitur.getText().trim();

            if (nama.isEmpty() || jenis == null || fitur.isEmpty()) {
                throw new IllegalArgumentException(
                    "Semua kolom harus diisi."
                );
            }

            int id = 1;

            for (RentalPSBase rental : sistem.getDaftarRental()) {
                if (rental.getIdRental() >= id) {
                    id = rental.getIdRental() + 1;
                }
            }

            RentalPSBase rentalBaru;

            switch (jenis) {

                case "PS3":
                    int jumlahStik = Integer.parseInt(fitur);

                    rentalBaru = new RentalPS3(
                        id, nama, durasi, jumlahStik
                    );
                    break;

                case "PS4":
                    rentalBaru = new RentalPS4(
                        id, nama, durasi, fitur
                    );
                    break;

                case "PS5":
                    rentalBaru = new RentalPS5(
                        id, nama, durasi, fitur
                    );
                    break;

                default:
                    throw new IllegalArgumentException(
                        "Jenis PS tidak valid."
                    );
            }

            sistem.tambahRental(rentalBaru);
            sistem.simpanDataKeFile();

            tampilkanDashboard();

            Alert sukses = new Alert(Alert.AlertType.INFORMATION);
            sukses.setTitle("Berhasil");
            sukses.setHeaderText(null);
            sukses.setContentText("Data rental berhasil ditambahkan.");
            sukses.showAndWait();

        } catch (NumberFormatException e) {

            tampilkanPeringatan(
                "Durasi dan jumlah stik harus berupa angka."
            );

        } catch (IllegalArgumentException e) {

            tampilkanPeringatan(e.getMessage());
        }
    }

    // ==============================
    // MENAMPILKAN DATA ANGGOTA
    // ==============================

    private void tampilkanDataAnggota() {

        StringBuilder hasil = new StringBuilder();

        hasil.append("DAFTAR ANGGOTA RENTAL\n");
        hasil.append("==============================\n\n");

        if (sistem.getDaftarAnggota().isEmpty()) {

            hasil.append("Belum ada data anggota.");

        } else {

            for (PelangganRental anggota :
                    sistem.getDaftarAnggota().values()) {

                hasil.append("ID: ")
                    .append(anggota.getIdPelanggan())
                    .append("\n");

                hasil.append("Nama: ")
                    .append(anggota.getNamaPelanggan())
                    .append("\n");

                hasil.append("------------------------------\n");
            }
        }

        areaData.setText(hasil.toString());
    }

    private void tampilkanPeringatan(String pesan) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Peringatan");
        alert.setHeaderText("Data belum dapat diproses");
        alert.setContentText(pesan);

        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
