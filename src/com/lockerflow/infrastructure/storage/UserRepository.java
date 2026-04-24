package com.lockerflow.infrastructure.storage;

import com.lockerflow.domain.model.User;
import com.lockerflow.domain.model.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private final List<User> users;

    public UserRepository() {
        this.users = new ArrayList<>();
        // Algunos usuarios por defecto para probar
        users.add(new User("CO-1", "Servipax Courier", Role.COURIER));
        users.add(new User("RC-1", "Ana Gomez", Role.RECIPIENT));
    }

    public void addUser(User user) {
        users.add(user);
    }

    public void removeUser(String id) {
        users.removeIf(u -> u.getId().equals(id));
    }

    public List<User> getAll() {
        return users;
    }

    public Optional<User> findById(String id) {
        return users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }
}
