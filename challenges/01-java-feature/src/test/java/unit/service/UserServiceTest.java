package unit.service;

import com.example.usermanagement.domain.User;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.service.UserService;
import fixtures.UserMother;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Nested
    @DisplayName("getUsers")
    class GetUsers {

        @Test
        @DisplayName("given repository has 3 users when getUsers is called then returns paged response with correct metadata")
        void shouldReturnPagedResponse_whenRepositoryHasUsers() {
            // Given
            var users = UserMother.users(3);
            var pageable = PageRequest.of(0, 20);
            var page = new PageImpl<>(users, pageable, 3L);
            when(userRepository.findAll(pageable)).thenReturn(page);

            // When
            var result = userService.getUsers(pageable);

            // Then
            assertThat(result.content()).hasSize(3);
            assertThat(result.totalElements()).isEqualTo(3L);
            assertThat(result.totalPages()).isEqualTo(1);
            assertThat(result.currentPage()).isEqualTo(0);
            assertThat(result.content().get(0).id()).isEqualTo(1L);
            assertThat(result.content().get(0).email()).isEqualTo("user1@example.com");
            verify(userRepository, times(1)).findAll(pageable);
        }

        @Test
        @DisplayName("given repository is empty when getUsers is called then returns empty content with zero totals")
        void shouldReturnEmptyContent_whenRepositoryIsEmpty() {
            // Given
            var pageable = PageRequest.of(0, 20);
            var emptyPage = new PageImpl<User>(List.of(), pageable, 0L);
            when(userRepository.findAll(pageable)).thenReturn(emptyPage);

            // When
            var result = userService.getUsers(pageable);

            // Then
            assertThat(result.content()).isEmpty();
            assertThat(result.totalElements()).isEqualTo(0L);
            assertThat(result.totalPages()).isEqualTo(0);
            assertThat(result.currentPage()).isEqualTo(0);
            verify(userRepository, times(1)).findAll(pageable);
        }

        @Test
        @DisplayName("given 25 total users when page 1 size 20 then returns 5 items with totalPages 2")
        void shouldReturnPartialContent_whenOnLastPage() {
            // Given
            var users = UserMother.users(5);
            var pageable = PageRequest.of(1, 20);
            var page = new PageImpl<>(users, pageable, 25L);
            when(userRepository.findAll(pageable)).thenReturn(page);

            // When
            var result = userService.getUsers(pageable);

            // Then
            assertThat(result.content()).hasSize(5);
            assertThat(result.totalElements()).isEqualTo(25L);
            assertThat(result.totalPages()).isEqualTo(2);
            assertThat(result.currentPage()).isEqualTo(1);
            verify(userRepository, times(1)).findAll(pageable);
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserById {

        @Test
        @DisplayName("given user exists when getUserById is called then returns present optional with user dto")
        void shouldReturnUserDto_whenUserExists() {
            // Given
            var user = UserMother.user(1L);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            // When
            var result = userService.getUserById(1L);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().id()).isEqualTo(1L);
            assertThat(result.get().email()).isEqualTo("user1@example.com");
            verify(userRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("given user does not exist when getUserById is called then returns empty optional")
        void shouldReturnEmpty_whenUserNotFound() {
            // Given
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            // When
            var result = userService.getUserById(99L);

            // Then
            assertThat(result).isEmpty();
            verify(userRepository, times(1)).findById(99L);
        }
    }
}
