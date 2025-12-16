package com.library.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.library.model.LibraryUser;

public class UserRepository {
    private final Map<String, LibraryUser> users = new ConcurrentHashMap<>();

    public LibraryUser save(LibraryUser user) {
        users.put(user.getId(), user);
        return user;
    }

    public Optional<LibraryUser> findById(String id) {
        return Optional.ofNullable(users.get(id));
    }

    public List<LibraryUser> findAll() {
        return new ArrayList<>(users.values());
    }

    public void delete(String id) {
        users.remove(id);
    }
}

