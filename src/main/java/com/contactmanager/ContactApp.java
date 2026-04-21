package com.contactmanager;

import com.contactmanager.controller.ContactController;
import com.contactmanager.dao.ContactDao;
import com.contactmanager.dao.InMemoryContactDao;
import com.contactmanager.service.ContactService;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class ContactApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        ContactDao dao = new InMemoryContactDao();
        ContactService service = new ContactService(dao);
        ContactController controller = new ContactController(service);

        BorderPane root = controller.createView();
        Scene scene = new Scene(root, 900, 600);

        primaryStage.setTitle("Менеджер контактів — ЛР10");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(750);
        primaryStage.setMinHeight(500);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
