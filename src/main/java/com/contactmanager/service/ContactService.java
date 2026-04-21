package com.contactmanager.service;

import com.contactmanager.dao.ContactDao;
import com.contactmanager.model.Contact;

import java.util.List;

public class ContactService {

    private final ContactDao contactDao;

    public ContactService(ContactDao contactDao) {
        this.contactDao = contactDao;
    }

    public Contact addContact(String name, String phone, String email) {
        validateName(name);
        validatePhone(phone);
        validateEmail(email);

        Contact contact = new Contact(contactDao.getNextId(), name.trim(), phone.trim(), email.trim());
        contactDao.add(contact);
        return contact;
    }

    public List<Contact> getAllContacts() {
        return contactDao.getAll();
    }

    public void updateContact(int id, String name, String phone, String email) {
        validateName(name);
        validatePhone(phone);
        validateEmail(email);

        Contact contact = new Contact(id, name.trim(), phone.trim(), email.trim());
        contactDao.update(contact);
    }

    public void deleteContact(int id) {
        contactDao.delete(id);
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Ім'я не може бути порожнім!");
        }
    }

    private void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Телефон не може бути порожнім!");
        }
        if (!phone.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Телефон повинен містити лише цифри!");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email не може бути порожнім!");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email повинен містити символ '@'!");
        }
    }
}
