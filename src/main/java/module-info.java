module com.contactmanager {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.contactmanager.model to javafx.base;
    exports com.contactmanager;
    exports com.contactmanager.controller;
    exports com.contactmanager.service;
    exports com.contactmanager.dao;
    exports com.contactmanager.model;
}
