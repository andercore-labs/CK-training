package com.andercore.usermgmt.service;

import com.andercore.usermgmt.model.PageResult;
import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public PageResult<User> getPage(int page, int size) {
        if (size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must not exceed " + MAX_PAGE_SIZE);
        }
        var users = userRepository.findAll(PageRequest.of(page, size));
        return new PageResult<>(users.getContent(), users.getTotalElements(), users.getTotalPages(), users.getNumber());
    }
}
