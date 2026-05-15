package com.andercore.usermgmt.service;

import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // TODO (CKT-2): Replace this with a paginated version.
    // Returning all users in a single call causes memory pressure at scale.
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
