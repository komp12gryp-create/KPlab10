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

public class ContactController {

    private final ContactService contactService;

    private TableView<Contact> tableView;
    private TextField nameField;
    private TextField phoneField;
    private TextField emailField;
    private Label statusLabel;
    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;

    private ObservableList<Contact> contactList;
    private int selectedContactId = -1;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
        this.contactList = FXCollections.observableArrayList();
    }

    public BorderPane createView() {
        BorderPane root = new BorderPane();

        Label titleLabel = new Label("Менеджер контактів");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        titleLabel.setPadding(new Insets(12, 20, 12, 20));
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        titleLabel.setAlignment(Pos.CENTER);
        root.setTop(titleLabel);

        tableView = createTableView();
        VBox tableContainer = new VBox(tableView);
        tableContainer.setPadding(new Insets(10));
        VBox.setVgrow(tableView, Priority.ALWAYS);
        root.setCenter(tableContainer);

        VBox formPanel = createFormPanel();
        root.setRight(formPanel);

        statusLabel = new Label("Готово");
        statusLabel.setPadding(new Insets(6, 12, 6, 12));
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        root.setBottom(statusLabel);

        refreshTable();

        return root;
    }

    @SuppressWarnings("unchecked")
    private TableView<Contact> createTableView() {
        TableView<Contact> table = new TableView<>();
        table.setPlaceholder(new Label("Немає контактів. Додайте перший!"));

        TableColumn<Contact, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(60);

        TableColumn<Contact, String> nameColumn = new TableColumn<>("Ім'я");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(180);

        TableColumn<Contact, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneColumn.setPrefWidth(150);

        TableColumn<Contact, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setPrefWidth(220);

        table.getColumns().addAll(idColumn, nameColumn, phoneColumn, emailColumn);
        table.setItems(contactList);

        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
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

    private VBox createFormPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(280);

        Label formTitle = new Label("Дані контакту");
        formTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        formTitle.setPadding(new Insets(0, 0, 6, 0));

        nameField = new TextField();
        nameField.setPromptText("Ім'я");

        phoneField = new TextField();
        phoneField.setPromptText("Телефон (лише цифри)");

        emailField = new TextField();
        emailField.setPromptText("Email");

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

        addButton.setOnAction(e -> handleAdd());
        updateButton.setOnAction(e -> handleUpdate());
        deleteButton.setOnAction(e -> handleDelete());
        clearButton.setOnAction(e -> handleClear());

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

    private void handleDelete() {
        if (selectedContactId == -1) {
            showError("Виберіть контакт для видалення!");
            return;
        }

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

    private void refreshTable() {
        contactList.setAll(contactService.getAllContacts());
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Помилка введення");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        setStatus("Помилка: " + message);
    }
}
