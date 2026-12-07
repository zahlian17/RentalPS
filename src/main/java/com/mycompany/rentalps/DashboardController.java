package com.mycompany.rentalps;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import java.time.LocalDate;

public class DashboardController {

    @FXML private VBox rootForm;
    @FXML private Label labelJudul;
    @FXML private TextField inputNama;
    @FXML private Spinner<Integer> inputDurasi;
    @FXML private ComboBox<String> pilihanPS;
    @FXML private TextField inputDetail;
    @FXML private DatePicker tanggalRental;
    @FXML private CheckBox checkboxKonfirmasi;
    @FXML private TextArea catatan;
    @FXML private Label labelPetunjuk;

    private SistemRentalPS sistem;
    private Runnable aksiSetelahSimpan;

    @FXML
    private void initialize() {
        // Komponen input: TextField, Spinner, ComboBox, DatePicker,
        // CheckBox, dan TextArea.
        inputDurasi.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 1)
        );

        pilihanPS.getItems().addAll("PS3", "PS4", "PS5");
        tanggalRental.setValue(LocalDate.now());

        pilihanPS.setOnAction(event -> perbaruiPetunjuk());

        // Event keyboard: Enter pada form menjalankan proses simpan.
        rootForm.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                simpanRental();
                event.consume();
            }
        });

        // Event mouse: klik judul menampilkan dialog bantuan.
        labelJudul.setOnMouseClicked(event ->
            DialogHelper.info("Petunjuk Form",
                "Isi semua data yang diminta, lalu tekan tombol Simpan.")
        );

        perbaruiPetunjuk();
    }

    public void setSistem(SistemRentalPS sistem) {
        this.sistem = sistem;
    }

    public void setAksiSetelahSimpan(Runnable aksi) {
        this.aksiSetelahSimpan = aksi;
    }

    private void perbaruiPetunjuk() {
        String jenis = pilihanPS.getValue();
        if ("PS3".equals(jenis)) {
            labelPetunjuk.setText("Isi detail dengan jumlah stik (1 sampai 4).");
            inputDetail.setPromptText("Contoh: 2");
        } else if ("PS4".equals(jenis)) {
            labelPetunjuk.setText("Isi detail dengan nama game favorit.");
            inputDetail.setPromptText("Contoh: FIFA");
        } else if ("PS5".equals(jenis)) {
            labelPetunjuk.setText("Isi detail dengan fitur unggulan PS5.");
            inputDetail.setPromptText("Contoh: Grafis 4K");
        } else {
            labelPetunjuk.setText("Pilih jenis PlayStation terlebih dahulu.");
            inputDetail.setPromptText("Informasi tambahan");
        }
    }

    @FXML
    private void simpanRental() {
        try {
            if (sistem == null) {
                throw new IllegalStateException("Sistem rental belum terhubung.");
            }

            // Validasi 1: nama tidak boleh kosong.
            String nama = inputNama.getText() == null
                ? "" : inputNama.getText().trim();
            if (nama.isEmpty()) {
                inputNama.requestFocus();
                throw new IllegalArgumentException("Nama penyewa wajib diisi.");
            }

            // Validasi 2: jenis PS wajib dipilih.
            String jenis = pilihanPS.getValue();
            if (jenis == null || jenis.isBlank()) {
                pilihanPS.requestFocus();
                throw new IllegalArgumentException("Pilih jenis PlayStation.");
            }

            // Validasi 3: detail wajib diisi.
            String detail = inputDetail.getText() == null
                ? "" : inputDetail.getText().trim();
            if (detail.isEmpty()) {
                inputDetail.requestFocus();
                throw new IllegalArgumentException("Informasi tambahan wajib diisi.");
            }

            // Validasi 4: tanggal rental wajib dipilih.
            if (tanggalRental.getValue() == null) {
                tanggalRental.requestFocus();
                throw new IllegalArgumentException("Tanggal rental wajib dipilih.");
            }

            // Validasi 5: persetujuan pengguna.
            if (!checkboxKonfirmasi.isSelected()) {
                throw new IllegalArgumentException(
                    "Centang konfirmasi sebelum menyimpan data.");
            }

            int durasi = inputDurasi.getValue();
            if (durasi <= 0) {
                throw new IllegalArgumentException("Durasi harus lebih dari 0 jam.");
            }

            int id = 1;
            for (RentalPSBase data : sistem.getDaftarRental()) {
                if (data.getIdRental() >= id) {
                    id = data.getIdRental() + 1;
                }
            }

            RentalPSBase rentalBaru;
            switch (jenis) {
                case "PS3":
                    // Try-catch akan menangani jika jumlah stik bukan angka.
                    int jumlahStik = Integer.parseInt(detail);
                    rentalBaru = new RentalPS3(id, nama, durasi, jumlahStik);
                    break;
                case "PS4":
                    rentalBaru = new RentalPS4(id, nama, durasi, detail);
                    break;
                case "PS5":
                    rentalBaru = new RentalPS5(id, nama, durasi, detail);
                    break;
                default:
                    throw new IllegalArgumentException("Jenis PS tidak dikenal.");
            }

            boolean lanjut = DialogHelper.konfirmasi(
                "Konfirmasi Penyimpanan",
                "Simpan data rental atas nama " + nama + "?"
            );
            if (!lanjut) return;

            sistem.tambahRental(rentalBaru);
            sistem.simpanDataKeFile();

            DialogHelper.sukses(
                "Data rental berhasil ditambahkan.\n"
                + "ID Rental: " + id + "\n"
                + "Jenis: " + jenis + "\n"
                + "Tanggal: " + tanggalRental.getValue()
            );

            if (aksiSetelahSimpan != null) {
                aksiSetelahSimpan.run();
            }

        } catch (NumberFormatException e) {
            DialogHelper.error("Jumlah stik PS3 harus berupa angka bulat.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogHelper.peringatan(e.getMessage());
        } catch (Exception e) {
            DialogHelper.error("Terjadi kesalahan saat menyimpan: " + e.getMessage());
        }
    }

    @FXML
    private void bersihkanForm() {
        inputNama.clear();
        inputDurasi.getValueFactory().setValue(1);
        pilihanPS.getSelectionModel().clearSelection();
        inputDetail.clear();
        tanggalRental.setValue(LocalDate.now());
        checkboxKonfirmasi.setSelected(false);
        catatan.clear();
        perbaruiPetunjuk();
        inputNama.requestFocus();
    }

    @FXML
    private void kembaliKeDashboard() {
        if (DialogHelper.konfirmasi(
                "Kembali ke Dashboard",
                "Kembali tanpa menyimpan perubahan?")) {
            if (aksiSetelahSimpan != null) {
                aksiSetelahSimpan.run();
            }
        }
    }

    @FXML
    private void tampilkanDialogCatatan() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Dialog Catatan");
        dialog.setHeaderText("Catatan tambahan rental");
        dialog.setContentText("Masukkan catatan:");
        dialog.showAndWait().ifPresent(catatan::setText);
    }
}
