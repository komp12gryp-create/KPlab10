package com.contactmanager.dao;

import com.contactmanager.model.Contact;
import java.util.List;

/**
 * Інтерфейс DAO (Data Access Object) для сутності Contact.
 *
 * Визначає набір CRUD-операцій для роботи з даними.
 * Конкретна реалізація (in-memory, JDBC тощо) обирається окремо.
 *
 * При переході до ЛР11 цей інтерфейс залишиться незмінним,
 * а зміниться лише реалізація (з List на JDBC + MySQL).
 */
public interface ContactDao {

    /**
     * Додає новий контакт до сховища даних.
     *
     * @param contact контакт для додавання
     */
    void add(Contact contact);

    /**
     * Повертає список усіх контактів.
     *
     * @return список контактів
     */
    List<Contact> getAll();

    /**
     * Оновлює існуючий контакт за його id.
     *
     * @param contact контакт з оновленими даними
     */
    void update(Contact contact);

    /**
     * Видаляє контакт за його id.
     *
     * @param id ідентифікатор контакту для видалення
     */
    void delete(int id);

    /**
     * Генерує наступний унікальний ідентифікатор.
     *
     * @return новий унікальний id
     */
    int getNextId();
}
