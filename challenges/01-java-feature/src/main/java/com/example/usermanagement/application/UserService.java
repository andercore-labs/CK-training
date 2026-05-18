package com.example.usermanagement.application;

import com.example.usermanagement.domain.UserEntity;
import com.example.usermanagement.domain.UserId;
import com.example.usermanagement.domain.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserPort userPort;

    public UserService(UserPort userPort) {
        this.userPort = userPort;
    }

    public PagedResponse<UserEntity> getUsers(int page, int size) {
        log.debug("Fetching users: page={}, size={}", page, size);
        return userPort.findAll(page, size);
    }

    public UserEntity getUser(UserId id) {
        return userPort.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    }
}
