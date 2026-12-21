package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

/** Controller untuk CharacterView.fxml: mengatur alur View dan Model, tanpa aturan bisnis. */
public class CharacterController {

    // Field di bawah diisi otomatis oleh FXMLLoader: namanya HARUS sama dengan fx:id di FXML
    @FXML private Label countLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;
    @FXML private Label avgLevelLabel;                        // Mini-Challenge 2
    @FXML private Label nameCounter;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private ComboBox<String> filterCombo;

    // Tampilan kartu untuk tiga keadaan
    private static final String CARD_BASE = "-fx-background-radius: 6; -fx-padding: 8 12; ";
    private static final String CARD_NORMAL = CARD_BASE + "-fx-background-color: #dfe6e9;";
    private static final String CARD_HOVER = CARD_BASE + "-fx-background-color: #b2bec3;";
    private static final String CARD_SELECTED = CARD_BASE + "-fx-background-color: #74b9ff;";

    private String selectedName;                              // null = tidak ada kartu terpilih
    private CharacterManager manager;                         // Model, diserahkan oleh Application

    /** Dipanggil FXMLLoader setelah semua field @FXML terisi. */
    @FXML
    private void initialize() {
        typeCombo.getItems().setAll(CharacterType.values());  // isi pilihan role dari enum
        typeCombo.getSelectionModel().selectFirst();          // pilihan awal = role pertama
        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 1)); // 0-100 agar nilai salah ditolak Model
        filterCombo.getItems().add("Semua");
        for (CharacterType type : CharacterType.values()) {
            filterCombo.getItems().add(type.name());
        }
        filterCombo.getSelectionModel().selectFirst();

        // ChangeListener: terpanggil setiap isi kolom nama berubah
        nameField.textProperty().addListener((obs, oldText, newText) -> {
            nameCounter.setText(newText.length() + "/20");
            saveButton.setDisable(newText.trim().isEmpty());
            clearMessage();
        });
        saveButton.setDisable(true);                          // awalnya nama masih kosong

        // Fitur sendiri: tombol Delete di keyboard menghapus kartu terpilih
        cardsBox.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                handleDelete();
            }
        });
        clearMessage();
    }

    /** Dipanggil Application setelah FXML dimuat: menyerahkan Model lalu menggambar daftar. */
    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    /** Dari onAction="#handleSave": baca, bersihkan, validasi, serahkan ke Model. */
    @FXML
    private void handleSave() {
        clearMessage();                                       // hapus sisa error sebelumnya

        String name = nameField.getText().trim();             // 1-2. baca + bersihkan
        String problem = validateName(name);                  // 3. validasi bentuk nama
        if (problem != null) {
            showError(problem, nameField);                    // gagal: pesan + tandai field
            nameField.requestFocus();                         // kursor kembali ke field bermasalah
            return;                                           // HENTIKAN: jangan sentuh Model
        }

        int level;
        try {
            level = Integer.parseInt(levelSpinner.getEditor().getText().trim()); // String -> int
        } catch (NumberFormatException ex) {
            showError("Level harus berupa angka", levelSpinner);
            return;
        }

        CharacterType role = typeCombo.getValue();            // sudah bertipe CharacterType: tanpa cast

        try {
            manager.addCharacter(new Character(name, role, level)); // Model menjaga aturannya sendiri
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), levelSpinner);         // tampilkan pesan dari Model apa adanya
            return;
        }

        resetForm();                                          // sukses: kosongkan form
        showSuccess("Tersimpan: " + name);
        refreshList();                                        // gambar ulang daftar dari Model
    }

    /** Tombol Reset. */
    @FXML
    private void handleReset() {
        resetForm();
    }

    /** Mengosongkan form dan pesan. */
    private void resetForm() {
        nameField.clear();
        typeCombo.getSelectionModel().selectFirst();
        levelSpinner.getValueFactory().setValue(1);
        levelSpinner.getEditor().setText("1");
        clearMessage();
        nameField.requestFocus();
    }

    /** Dari onKeyPressed pada kolom nama: Esc mengosongkan form. */
    @FXML
    private void handleNameKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            resetForm();
        }
    }

    /** Dari onAction pada filterCombo. */
    @FXML
    private void handleFilter() {
        refreshList();
    }

    /** Mengembalikan pesan error pertama, atau null bila nama lolos. Hanya MEMERIKSA. */
    private String validateName(String name) {
        if (name.isEmpty())                 return "Nama wajib diisi";           // kelengkapan
        if (name.length() < 3 || name.length() > 20)
                                            return "Nama harus 3-20 karakter";   // panjang
        if (!name.matches("[A-Za-z ]+"))    return "Nama hanya huruf dan spasi"; // format
        if (manager.isNameTaken(name))      return "Nama sudah dipakai";         // keunikan (Model)
        return null;
    }

    /** Membangun ulang kartu dari data Model dan memperbarui penghitung. */
    private void refreshList() {
        if (manager == null) {                                // Model belum diserahkan
            return;
        }
        String filter = filterCombo.getValue();
        List<Character> shown = (filter == null || filter.equals("Semua"))
                ? manager.getAllCharacters()
                : manager.findByType(CharacterType.valueOf(filter)); // penyaringan oleh Model
        cardsBox.getChildren().clear();                       // buang kartu lama
        for (Character c : shown) {
            cardsBox.getChildren().add(createCard(c));
        }
        int total = manager.getTotalCharacters();
        countLabel.setText(shown.size() + " dari " + total + " karakter");
        // pilihan dibatalkan bila kartunya tersembunyi oleh filter
        if (cardsBox.getChildren().stream().noneMatch(n -> n.getUserData().equals(selectedName))) {
            selectedName = null;
        }
        updateSelection();
        avgLevelLabel.setText(String.format("Rata-rata level: %.1f", manager.getAverageLevel()));
    }

    private Label createCard(Character c) {
        String info = c.getName() + " | " + c.getType()
                    + " | Lv." + c.getLevel()
                    + " | HP:" + c.getHitPoints()
                    + " | ATK:" + c.getAttackPower();
        Label card = new Label(info);
        card.setMaxWidth(Double.MAX_VALUE);                   // kartu selebar daftar
        card.setUserData(c.getName());                        // penanda kartu milik siapa
        card.setStyle(CARD_NORMAL);

        card.setOnMouseEntered(event -> {
            if (!c.getName().equals(selectedName)) {          // jangan timpa warna terpilih
                card.setStyle(CARD_HOVER);
            }
        });
        card.setOnMouseExited(event -> {
            if (!c.getName().equals(selectedName)) {
                card.setStyle(CARD_NORMAL);
            }
        });
        card.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {                 // klik lagi = batal pilih
                selectedName = c.getName().equals(selectedName) ? null : c.getName();
                updateSelection();
                cardsBox.requestFocus();                      // agar tombol Delete diterima
            } else if (event.getClickCount() == 2) {          // klik ganda: salin nama
                selectedName = c.getName();                   // kartu tetap terpilih
                updateSelection();
                nameField.setText(c.getName());
                nameField.requestFocus();
            }
        });
        return card;
    }

    /** Tombol Hapus: penghapusan dilakukan Model. */
    @FXML
    private void handleDelete() {
        if (selectedName == null) {
            return;
        }
        String name = selectedName;
        if (manager.removeCharacter(name)) {
            selectedName = null;
            refreshList();
            showSuccess("Dihapus: " + name);
        }
    }

    /** Mewarnai kartu sesuai pilihan dan menampilkan detailnya di bar status. */
    private void updateSelection() {
        deleteButton.setDisable(selectedName == null);        // aktif hanya bila ada pilihan
        for (Node node : cardsBox.getChildren()) {
            node.setStyle(node.getUserData().equals(selectedName) ? CARD_SELECTED : CARD_NORMAL);
        }
        if (selectedName == null) {
            statusLabel.setText("Total: " + manager.getTotalCharacters() + " karakter  |  Siap");
        } else {
            Character c = manager.findByName(selectedName);
            statusLabel.setText("Dipilih: " + c.getName() + " | " + c.getType() + " | Lv." + c.getLevel()
                    + " | HP:" + c.getHitPoints() + " | ATK:" + c.getAttackPower());
        }
    }

    private void showError(String text, Control source) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #d63031;");
        source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");  // tanda selain warna teks
    }

    private void showSuccess(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
    }

    private void clearMessage() {
        messageLabel.setText(" ");
        messageLabel.setStyle("");
        nameField.setStyle("");                               // pulihkan tampilan asli
        levelSpinner.setStyle("");
    }
}