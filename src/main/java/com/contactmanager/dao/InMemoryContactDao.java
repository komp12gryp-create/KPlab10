package com.contactmanager.dao;

import com.contactmanager.model.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Реалізація DAO для зберігання контактів у оперативній пам'яті (in-memory).
 *
 * Використовує ArrayList як сховище даних.
 * У ЛР11 ця реалізація буде замінена на JdbcContactDao,
 * що працює з MySQL через JDBC.
 */
public class InMemoryContactDao implements ContactDao {

    private final List<Contact> contacts = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    @Override
    public void add(Contact contact) {
        contacts.add(contact);
    }

    @Override
    public List<Contact> getAll() {
        return new ArrayList<>(contacts);
    }

    @Override
    public void update(Contact contact) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getId() == contact.getId()) {
                contacts.set(i, contact);
                return;
            }
        }
    }

    @Override
    public void delete(int id) {
        contacts.removeIf(c -> c.getId() == id);
    }

    @Override
    public int getNextId() {
        return idCounter.getAndIncrement();
    }
}
