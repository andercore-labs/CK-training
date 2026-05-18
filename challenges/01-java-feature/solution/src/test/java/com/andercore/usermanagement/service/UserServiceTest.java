package com.andercore.usermanagement.service;

import com.andercore.usermanagement.domain.User;
import com.andercore.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findAllPaginated_passesPageableToRepository() {
        Pageable pageable = PageRequest.of(2, 5);
        when(userRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        userService.findAllPaginated(pageable);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).findAll(captor.capture());
        assertThat(captor.getValue()).isEqualTo(pageable);
    }

    @Test
    void findAllPaginated_returnsRepositoryPage() {
        Pageable pageable = PageRequest.of(0, 2);
        List<User> users = List.of(
                new User(1L, "Ada Lovelace", "ada@example.com"),
                new User(2L, "Alan Turing", "alan@example.com")
        );
        Page<User> repoPage = new PageImpl<>(users, pageable, 2);
        when(userRepository.findAll(pageable)).thenReturn(repoPage);

        Page<User> result = userService.findAllPaginated(pageable);

        assertThat(result).isSameAs(repoPage);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2L);
    }

    @Test
    void findAllPaginated_emptyRepositoryResult() {
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<User> result = userService.findAllPaginated(pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getTotalPages()).isZero();
    }
}
