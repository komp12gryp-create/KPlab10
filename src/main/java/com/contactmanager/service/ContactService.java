package com.contactmanager.service;

import com.contactmanager.dao.ContactDao;
import com.contactmanager.model.Contact;

import java.util.List;

/**
 * Сервісний шар (бізнес-логіка) для роботи з контактами.
 *
 * Містить валідацію даних та координує взаємодію між Controller і DAO.
 * Не залежить від GUI та конкретної реалізації DAO.
 */
public class ContactService {

    private final ContactDao contactDao;

    /**
     * Конструктор, що приймає реалізацію DAO.
     * Дозволяє підміняти реалізацію (in-memory → JDBC) без змін у Service.
     *
     * @param contactDao реалізація DAO
     */
    public ContactService(ContactDao contactDao) {
        this.contactDao = contactDao;
    }

    /**
     * Додає новий контакт з валідацією даних.
     *
     * @param name  ім'я контакту
     * @param phone телефон (лише цифри)
     * @param email електронна пошта (повинна містити "@")
     * @return створений контакт
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    public Contact addContact(String name, String phone, String email) {
        validateName(name);
        validatePhone(phone);
        validateEmail(email);

        Contact contact = new Contact(contactDao.getNextId(), name.trim(), phone.trim(), email.trim());
        contactDao.add(contact);
        return contact;
    }

    /**
     * Повертає список усіх контактів.
     *
     * @return список контактів
     */
    public List<Contact> getAllContacts() {
        return contactDao.getAll();
    }

    /**
     * Оновлює існуючий контакт з валідацією нових даних.
     *
     * @param id    ідентифікатор контакту
     * @param name  нове ім'я
     * @param phone новий телефон
     * @param email новий email
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    public void updateContact(int id, String name, String phone, String email) {
        validateName(name);
        validatePhone(phone);
        validateEmail(email);

        Contact contact = new Contact(id, name.trim(), phone.trim(), email.trim());
        contactDao.update(contact);
    }

    /**
     * Видаляє контакт за ідентифікатором.
     *
     * @param id ідентифікатор контакту
     */
    public void deleteContact(int id) {
        contactDao.delete(id);
    }

    // --- Приватні методи валідації ---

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
