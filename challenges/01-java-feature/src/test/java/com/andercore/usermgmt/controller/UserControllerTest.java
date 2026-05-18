package com.andercore.usermgmt.controller;

import com.andercore.usermgmt.model.PageResult;
import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void getUser_existingId_returns200() throws Exception {
        User user = new User();
        user.setEmail("alice@example.com");
        user.setFullName("Alice");
        user.setStatus("ACTIVE");

        when(userService.getUserById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void getUser_unknownId_returns404() throws Exception {
        when(userService.getUserById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUsers_defaultParams_returnsPaginatedResponse() throws Exception {
        var user = new User();
        user.setEmail("alice@example.com");
        user.setFullName("Alice");
        user.setStatus("ACTIVE");

        when(userService.getPage(0, 20))
                .thenReturn(new PageResult<>(List.of(user), 1L, 1, 0));

        mockMvc.perform(get("/users").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("alice@example.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.currentPage").value(0));
    }

    @Test
    void getUsers_sizeExceedsMax_returns400() throws Exception {
        when(userService.getPage(0, 101))
                .thenThrow(new IllegalArgumentException("size must not exceed 100"));

        mockMvc.perform(get("/users").param("page", "0").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("size must not exceed 100"));
    }

    @Test
    void getUsers_outOfRangePage_returnsEmptyContent() throws Exception {
        when(userService.getPage(999, 20))
                .thenReturn(new PageResult<>(List.of(), 42L, 3, 999));

        mockMvc.perform(get("/users").param("page", "999").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(42))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.currentPage").value(999));
    }
}
