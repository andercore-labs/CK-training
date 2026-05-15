package com.andercore.usermgmt.repository;

import com.andercore.usermgmt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
