
package com.unpri.charactermanager.controller;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class CharacterController {

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<CharacterType> typeCombo;

    @FXML
    private Spinner<Integer> levelSpinner;

    @FXML
    private Label messageLabel;

    @FXML
    private VBox cardsBox;

    @FXML
    private Label countLabel;

    @FXML
    private Label avgLevelLabel;

    @FXML
    private Label statusLabel;

    private CharacterManager manager;

    @FXML
    public void initialize() {

        // Mengisi pilihan tipe karakter
        typeCombo.getItems().setAll(CharacterType.values());

        // Mengatur rentang level karakter
        levelSpinner.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1)
        );

        messageLabel.setText("");
        statusLabel.setText("Ready");
    }

    // Menghubungkan Controller dengan Model
    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    // Menyimpan karakter baru
    @FXML
    private void handleSave() {

        if (manager == null) {
            messageLabel.setText("Manager belum tersedia.");
            return;
        }

        try {
            String name = nameField.getText().trim();
            CharacterType type = typeCombo.getValue();
            int level = levelSpinner.getValue();

            // Validasi nama
            if (name.isEmpty()) {
                messageLabel.setText(
                    "Nama karakter tidak boleh kosong!"
                );
                return;
            }

            // Validasi tipe karakter
            if (type == null) {
                messageLabel.setText(
                    "Pilih tipe karakter terlebih dahulu!"
                );
                return;
            }

            // Memeriksa nama duplikat
            if (manager.isNameTaken(name)) {
                messageLabel.setText(
                    "Nama karakter sudah digunakan!"
                );
                return;
            }

            // Membuat objek karakter baru
            Character character = new Character(name, type, level);

            // Menambahkan karakter ke Model
            boolean success = manager.addCharacter(character);

            if (success) {
                messageLabel.setText(
                    "Karakter berhasil ditambahkan!"
                );

                handleReset();
                refreshList();

            } else {
                messageLabel.setText(
                    "Gagal menambahkan karakter!"
                );
            }

        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    // Mengosongkan form input
    @FXML
    private void handleReset() {

        nameField.clear();
        typeCombo.getSelectionModel().clearSelection();

        if (levelSpinner.getValueFactory() != null) {
            levelSpinner.getValueFactory().setValue(1);
        }

        messageLabel.setText("");
    }

    // Memperbarui daftar dan statistik karakter
    private void refreshList() {

        if (manager == null) {
            return;
        }

        cardsBox.getChildren().clear();

        for (Character character : manager.getAllCharacters()) {

            VBox card = new VBox(5);

            card.setStyle(
                "-fx-background-color: #263449;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 15;"
            );

            Label nameLabel = new Label(character.getName());

            nameLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
            );

            Label detailLabel = new Label(
                "Type: " + character.getType() +
                " | Level: " + character.getLevel() +
                " | HP: " + character.getHitPoints() +
                " | Attack: " + character.getAttackPower()
            );

            detailLabel.setStyle(
                "-fx-text-fill: #cbd5e1;"
            );

            card.getChildren().addAll(
                nameLabel,
                detailLabel
            );

            cardsBox.getChildren().add(card);
        }

        // Memperbarui jumlah karakter
        countLabel.setText(
            "Total Characters: " + manager.getTotalCharacters()
        );

        // Memperbarui rata-rata level
        avgLevelLabel.setText(
            String.format(
                "Average Level: %.2f",
                manager.getAverageLevel()
            )
        );

        statusLabel.setText("Character list updated");
    }
}
