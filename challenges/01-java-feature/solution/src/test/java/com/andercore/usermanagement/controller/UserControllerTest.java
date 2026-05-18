package com.andercore.usermanagement.controller;

import com.andercore.usermanagement.domain.User;
import com.andercore.usermanagement.service.UserService;
import com.andercore.usermanagement.web.ValidationExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(ValidationExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void getUsers_happyPath_returnsPagedResponse() throws Exception {
        List<User> users = List.of(
                new User(1L, "Ada Lovelace", "ada@example.com"),
                new User(2L, "Alan Turing", "alan@example.com")
        );
        Page<User> page = new PageImpl<>(users, PageRequest.of(0, 2), 5);
        when(userService.findAllPaginated(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/users").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.currentPage").value(0));
    }

    @Test
    void getUsers_defaults_appliesPage0Size20() throws Exception {
        Page<User> page = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);
        when(userService.findAllPaginated(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPage").value(0));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(userService).findAllPaginated(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(20);
    }

    @Test
    void getUsers_sizeExceedsCap_returns400() throws Exception {
        mockMvc.perform(get("/users").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getUsers_sizeAtCap_returns200() throws Exception {
        Page<User> page = new PageImpl<>(List.of(), PageRequest.of(0, 100), 0);
        when(userService.findAllPaginated(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/users").param("size", "100"))
                .andExpect(status().isOk());
    }

    @Test
    void getUsers_negativePage_returns400() throws Exception {
        mockMvc.perform(get("/users").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getUsers_sizeZero_returns400() throws Exception {
        mockMvc.perform(get("/users").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getUsers_emptyResult_returnsEmptyContent() throws Exception {
        Page<User> empty = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);
        when(userService.findAllPaginated(any(Pageable.class))).thenReturn(empty);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.currentPage").value(0));
    }

    @Test
    void getUsers_lastPage_partialFillReturnsCorrectMetadata() throws Exception {
        List<User> tail = List.of(
                new User(21L, "User Twenty One", "u21@example.com"),
                new User(22L, "User Twenty Two", "u22@example.com"),
                new User(23L, "User Twenty Three", "u23@example.com")
        );
        Page<User> page = new PageImpl<>(tail, PageRequest.of(2, 10), 23);
        when(userService.findAllPaginated(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/users").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.totalElements").value(23))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.currentPage").value(2));
    }

    @Test
    void getUserById_existing_returns200() throws Exception {
        when(userService.findById(1L))
                .thenReturn(Optional.of(new User(1L, "Ada Lovelace", "ada@example.com")));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void getUserById_missing_returns404() throws Exception {
        when(userService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound());
    }
}
