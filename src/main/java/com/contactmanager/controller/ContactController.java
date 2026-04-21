package com.contactmanager.controller;

import com.contactmanager.model.Contact;
import com.contactmanager.service.ContactService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/**
 * Controller — керування графічним інтерфейсом.
 *
 * Обробляє події користувача, отримує дані з GUI та
 * передає їх у Service. Не містить бізнес-логіки
 * та не працює напряму зі структурами даних (List).
 */
public class ContactController {

    private final ContactService contactService;

    // --- GUI-елементи ---
    private TableView<Contact> tableView;
    private TextField nameField;
    private TextField phoneField;
    private TextField emailField;
    private Label statusLabel;
    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;

    // Список для автоматичної синхронізації з TableView
    private ObservableList<Contact> contactList;

    // Зберігає id вибраного контакту для редагування
    private int selectedContactId = -1;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
        this.contactList = FXCollections.observableArrayList();
    }

    /**
     * Створює та повертає кореневий елемент інтерфейсу.
     *
     * @return BorderPane — головний layout застосунку
     */
    public BorderPane createView() {
        BorderPane root = new BorderPane();

        // --- Заголовок ---
        Label titleLabel = new Label("Менеджер контактів");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        titleLabel.setPadding(new Insets(12, 20, 12, 20));
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        titleLabel.setAlignment(Pos.CENTER);

        root.setTop(titleLabel);

        // --- Центральна частина: таблиця ---
        tableView = createTableView();
        VBox tableContainer = new VBox(tableView);
        tableContainer.setPadding(new Insets(10));
        VBox.setVgrow(tableView, Priority.ALWAYS);

        root.setCenter(tableContainer);

        // --- Права панель: форма введення ---
        VBox formPanel = createFormPanel();
        root.setRight(formPanel);

        // --- Нижня панель: статус ---
        statusLabel = new Label("Готово");
        statusLabel.setPadding(new Insets(6, 12, 6, 12));
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        root.setBottom(statusLabel);

        // Завантаження початкових даних
        refreshTable();

        return root;
    }

    /**
     * Створює та налаштовує TableView з колонками.
     */
    @SuppressWarnings("unchecked")
    private TableView<Contact> createTableView() {
        TableView<Contact> table = new TableView<>();
        table.setPlaceholder(new Label("Немає контактів. Додайте перший!"));

        // Колонка ID
        TableColumn<Contact, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(60);

        // Колонка Ім'я
        TableColumn<Contact, String> nameColumn = new TableColumn<>("Ім'я");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(180);

        // Колонка Телефон
        TableColumn<Contact, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneColumn.setPrefWidth(150);

        // Колонка Email
        TableColumn<Contact, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setPrefWidth(220);

        table.getColumns().addAll(idColumn, nameColumn, phoneColumn, emailColumn);
        table.setItems(contactList);

        // --- Listener: відстеження вибору рядка в таблиці ---
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        // Заповнюємо форму даними вибраного контакту
                        selectedContactId = newValue.getId();
                        nameField.setText(newValue.getName());
                        phoneField.setText(newValue.getPhone());
                        emailField.setText(newValue.getEmail());
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);
                        setStatus("Вибрано контакт: " + newValue.getName());
                    }
                }
        );

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        return table;
    }

    /**
     * Створює панель з формою введення та кнопками.
     */
    private VBox createFormPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(280);

        // Заголовок форми
        Label formTitle = new Label("Дані контакту");
        formTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        formTitle.setPadding(new Insets(0, 0, 6, 0));

        // Поля вводу
        nameField = new TextField();
        nameField.setPromptText("Ім'я");

        phoneField = new TextField();
        phoneField.setPromptText("Телефон (лише цифри)");

        emailField = new TextField();
        emailField.setPromptText("Email");

        // Кнопки
        addButton = new Button("Додати");
        updateButton = new Button("Редагувати");
        deleteButton = new Button("Видалити");
        clearButton = new Button("Очистити");

        addButton.setMaxWidth(Double.MAX_VALUE);
        updateButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setMaxWidth(Double.MAX_VALUE);

        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // --- Event Handlers ---

        // Додавання контакту
        addButton.setOnAction(e -> handleAdd());

        // Редагування контакту
        updateButton.setOnAction(e -> handleUpdate());

        // Видалення контакту
        deleteButton.setOnAction(e -> handleDelete());

        // Очищення форми
        clearButton.setOnAction(e -> handleClear());

        // Розділювач
        Separator separator = new Separator();

        VBox buttonBox = new VBox(8, addButton, updateButton, deleteButton,
                separator, clearButton);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        panel.getChildren().addAll(
                formTitle,
                new Label("Ім'я:"), nameField,
                new Label("Телефон:"), phoneField,
                new Label("Email:"), emailField,
                buttonBox
        );

        return panel;
    }

    // ==================== Event Handlers ====================

    /**
     * Обробник додавання нового контакту.
     * Отримує дані з форми та передає їх у Service.
     */
    private void handleAdd() {
        try {
            Contact contact = contactService.addContact(
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );
            refreshTable();
            handleClear();
            setStatus("Контакт \"" + contact.getName() + "\" успішно додано.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Обробник редагування вибраного контакту.
     * Отримує дані з форми, передає їх у Service разом з id.
     */
    private void handleUpdate() {
        if (selectedContactId == -1) {
            showError("Виберіть контакт для редагування!");
            return;
        }
        try {
            contactService.updateContact(
                    selectedContactId,
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );
            refreshTable();
            handleClear();
            setStatus("Контакт успішно оновлено.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Обробник видалення вибраного контакту.
     * Показує діалог підтвердження перед видаленням.
     */
    private void handleDelete() {
        if (selectedContactId == -1) {
            showError("Виберіть контакт для видалення!");
            return;
        }

        // Діалог підтвердження
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Підтвердження видалення");
        alert.setHeaderText("Видалити контакт?");
        alert.setContentText("Цю дію неможливо скасувати.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                contactService.deleteContact(selectedContactId);
                refreshTable();
                handleClear();
                setStatus("Контакт видалено.");
            }
        });
    }

    /**
     * Очищує форму та скидає стан вибору.
     */
    private void handleClear() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        selectedContactId = -1;
        tableView.getSelectionModel().clearSelection();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        setStatus("Готово");
    }

    /**
     * Оновлює дані в таблиці з Service/DAO.
     * Використовує ObservableList для автоматичної синхронізації з TableView.
     */
    private void refreshTable() {
        contactList.setAll(contactService.getAllContacts());
    }

    /**
     * Встановлює текст у рядок статусу.
     */
    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    /**
     * Показує діалог помилки валідації.
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Помилка введення");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        setStatus("Помилка: " + message);
    }
}
