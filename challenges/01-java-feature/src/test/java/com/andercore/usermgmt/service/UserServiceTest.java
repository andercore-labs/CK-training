package com.andercore.usermgmt.service;

import com.andercore.usermgmt.dto.PageResult;
import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    void getPage_validParams_returnsPageResult() {
        User alice = new User();
        alice.setEmail("alice@example.com");
        alice.setFullName("Alice");
        alice.setStatus("ACTIVE");

        PageRequest pageRequest = PageRequest.of(0, 20);
        Page<User> page = new PageImpl<>(List.of(alice), pageRequest, 1L);
        when(userRepository.findAll(pageRequest)).thenReturn(page);

        PageResult<User> result = userService.getPage(0, 20);

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).getEmail()).isEqualTo("alice@example.com");
        assertThat(result.totalElements()).isEqualTo(1L);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.currentPage()).isEqualTo(0);
        verify(userRepository).findAll(pageRequest);
    }

    @Test
    void getPage_sizeZero_throws() {
        assertThatThrownBy(() -> userService.getPage(0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("size must be between 1 and 100");
    }

    @Test
    void getPage_sizeOver100_throws() {
        assertThatThrownBy(() -> userService.getPage(0, 101))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("size must be between 1 and 100");
    }

    @Test
    void getPage_negativePage_throws() {
        assertThatThrownBy(() -> userService.getPage(-1, 20))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("page must be >= 0");
    }
}
