package com.example.usermanagement.outbound;

import com.example.usermanagement.application.PagedResponse;
import com.example.usermanagement.application.UserPort;
import com.example.usermanagement.domain.UserEntity;
import com.example.usermanagement.domain.UserId;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryAdapter implements UserPort {

    private final UserJpaRepository userJpaRepository;
    private final UserJpaMapper userJpaMapper;

    public UserRepositoryAdapter(UserJpaRepository userJpaRepository, UserJpaMapper userJpaMapper) {
        this.userJpaRepository = userJpaRepository;
        this.userJpaMapper = userJpaMapper;
    }

    @Override
    public Optional<UserEntity> findById(UserId id) {
        return userJpaRepository.findById(id.value())
            .map(userJpaMapper::toDomain);
    }

    @Override
    public PagedResponse<UserEntity> findAll(int page, int size) {
        var pageable = PageRequest.of(page, size);
        var jpaPage = userJpaRepository.findAll(pageable);
        var domainList = userJpaMapper.toDomainList(jpaPage.getContent());
        return new PagedResponse<>(
            domainList,
            jpaPage.getTotalElements(),
            jpaPage.getTotalPages(),
            jpaPage.getNumber()
        );
    }
}
