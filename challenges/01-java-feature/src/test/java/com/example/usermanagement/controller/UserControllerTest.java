package com.example.usermanagement.controller;

import com.example.usermanagement.dto.PagedUsersResponse;
import com.example.usermanagement.dto.UserDto;
import com.example.usermanagement.service.UserUseCase;
import fixtures.UserMother;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @Nested
    @DisplayName("GET /users")
    class GetUsers {

        @Test
        @DisplayName("given no query params when GET /users then returns 200 with currentPage 0 and default pagination")
        void shouldReturn200WithCurrentPage0_whenNoQueryParams() throws Exception {
            // Given
            var response = new PagedUsersResponse<>(List.of(UserMother.dto(1L)), 1L, 1, 0);
            when(userUseCase.getUsers(any(Pageable.class))).thenReturn(response);

            // When / Then
            mockMvc.perform(get("/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentPage").value(0))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.totalPages").value(1))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].id").value(1));
            verify(userUseCase, times(1)).getUsers(any(Pageable.class));
        }

        @Test
        @DisplayName("given size 101 when GET /users then returns 400 with descriptive error message")
        void shouldReturn400WithErrorMessage_whenSizeExceedsMax() throws Exception {
            // When / Then
            mockMvc.perform(get("/users").param("size", "101"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("size must not exceed 100"));
            verify(userUseCase, never()).getUsers(any(Pageable.class));
        }

        @Test
        @DisplayName("given size 100 when GET /users then returns 200 and boundary is accepted")
        void shouldReturn200_whenSizeIsAtMaxBoundary() throws Exception {
            // Given
            var response = new PagedUsersResponse<UserDto>(List.of(), 0L, 0, 0);
            when(userUseCase.getUsers(any(Pageable.class))).thenReturn(response);

            // When / Then
            mockMvc.perform(get("/users").param("size", "100"))
                    .andExpect(status().isOk());
            verify(userUseCase, times(1)).getUsers(any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("GET /users/{id}")
    class GetUserById {

        @Test
        @DisplayName("given valid user id when GET /users/{id} then returns 200 with single user unchanged")
        void shouldReturn200WithSingleUser_whenGetByIdCalled() throws Exception {
            // Given
            var dto = UserMother.dto(1L);
            when(userUseCase.getUserById(1L)).thenReturn(Optional.of(dto));

            // When / Then
            mockMvc.perform(get("/users/{id}", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.email").value(dto.email()))
                    .andExpect(jsonPath("$.name").value(dto.name()));
            verify(userUseCase, times(1)).getUserById(1L);
        }

        @Test
        @DisplayName("given unknown user id when GET /users/{id} then returns 404")
        void shouldReturn404_whenUserNotFound() throws Exception {
            // Given
            when(userUseCase.getUserById(99L)).thenReturn(Optional.empty());

            // When / Then
            mockMvc.perform(get("/users/{id}", 99L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("User with id 99 does not exist."));
            verify(userUseCase, times(1)).getUserById(99L);
        }
    }
}
