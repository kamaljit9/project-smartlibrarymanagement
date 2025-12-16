package com.library.service;

import java.util.List;
import java.util.Optional;

import com.library.model.LibraryUser;
import com.library.repository.UserRepository;
import com.library.utils.IdGenerator;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LibraryUser addUser(String name, String email) {
        LibraryUser user = new LibraryUser(IdGenerator.newId(), name, email);
        return userRepository.save(user);
    }

    public Optional<LibraryUser> findById(String id) {
        return userRepository.findById(id);
    }

    public List<LibraryUser> listUsers() {
        return userRepository.findAll();
    }

    public LibraryUser updateUser(String id, String name, String email) {
        LibraryUser existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        existing.setName(name);
        existing.setEmail(email);
        return existing;
    }

    public void deleteUser(String id) {
        userRepository.delete(id);
    }
}

