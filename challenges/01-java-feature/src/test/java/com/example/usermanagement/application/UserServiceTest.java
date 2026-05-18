package com.example.usermanagement.application;

import com.example.usermanagement.UserMother;
import com.example.usermanagement.domain.UserId;
import com.example.usermanagement.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserPort userPort;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("given users exist when getUsers with default params then returns paginated response")
    void shouldReturnPagedResponse_whenUsersExist() {
        // Given
        var alice = UserMother.alice();
        var pagedResponse = UserMother.singlePageOf(alice);
        when(userPort.findAll(0, 20)).thenReturn(pagedResponse);

        // When
        var result = userService.getUsers(0, 20);

        // Then
        assertThat(result.content()).containsExactly(alice);
        assertThat(result.totalElements()).isEqualTo(1L);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.currentPage()).isEqualTo(0);
        verify(userPort, times(1)).findAll(0, 20);
    }

    @Test
    @DisplayName("given no users on page when getUsers then returns empty content")
    void shouldReturnEmptyContent_whenNoUsersOnPage() {
        // Given
        when(userPort.findAll(0, 20)).thenReturn(UserMother.emptyPage());

        // When
        var result = userService.getUsers(0, 20);

        // Then
        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
        assertThat(result.totalPages()).isZero();
        verify(userPort, times(1)).findAll(0, 20);
    }

    @Test
    @DisplayName("given 21 users when requesting page 1 then returns correct last-page metadata")
    void shouldReturnCorrectMetadata_whenOnLastPage() {
        // Given
        var alice = UserMother.alice();
        var lastPage = UserMother.lastPageOf(alice, 21L, 2, 1);
        when(userPort.findAll(1, 20)).thenReturn(lastPage);

        // When
        var result = userService.getUsers(1, 20);

        // Then
        assertThat(result.totalElements()).isEqualTo(21L);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.currentPage()).isEqualTo(1);
        assertThat(result.content()).containsExactly(alice);
        verify(userPort, times(1)).findAll(1, 20);
    }

    @Test
    @DisplayName("given user exists when getUser then returns the user entity")
    void shouldReturnUser_whenUserExists() {
        // Given
        var alice = UserMother.alice();
        when(userPort.findById(UserMother.ALICE_ID)).thenReturn(Optional.of(alice));

        // When
        var result = userService.getUser(UserMother.ALICE_ID);

        // Then
        assertThat(result).isEqualTo(alice);
        verify(userPort, times(1)).findById(UserMother.ALICE_ID);
    }

    @Test
    @DisplayName("given user does not exist when getUser then throws UserNotFoundException")
    void shouldThrowUserNotFoundException_whenUserDoesNotExist() {
        // Given
        var missingId = new UserId(99L);
        when(userPort.findById(missingId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> userService.getUser(missingId))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessageContaining("User not found: 99");
        verify(userPort, times(1)).findById(missingId);
    }
}
