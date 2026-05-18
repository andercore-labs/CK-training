package com.andercore.usermgmt.controller;

import com.andercore.usermgmt.dto.PageResult;
import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(ApiExceptionHandler.class)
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
    void getUsers_defaultParams_returnsPagedResponseWithMetadata() throws Exception {
        User user = new User();
        user.setEmail("alice@example.com");
        user.setFullName("Alice");
        user.setStatus("ACTIVE");

        PageResult<User> result = new PageResult<>(List.of(user), 137L, 7, 0);
        when(userService.getPage(0, 20)).thenReturn(result);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("alice@example.com"))
                .andExpect(jsonPath("$.totalElements").value(137))
                .andExpect(jsonPath("$.totalPages").value(7))
                .andExpect(jsonPath("$.currentPage").value(0));

        verify(userService).getPage(0, 20);
    }

    @Test
    void getUsers_customParams_passesThroughToService() throws Exception {
        when(userService.getPage(2, 50)).thenReturn(new PageResult<>(List.of(), 0L, 0, 2));

        mockMvc.perform(get("/users?page=2&size=50"))
                .andExpect(status().isOk());

        verify(userService).getPage(2, 50);
    }

    @Test
    void getUsers_sizeOver100_returns400() throws Exception {
        when(userService.getPage(anyInt(), anyInt()))
                .thenThrow(new IllegalArgumentException("size must be between 1 and 100"));

        mockMvc.perform(get("/users?size=101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("size must be between 1 and 100"));
    }

    @Test
    void getUsers_pageBeyondData_returnsEmptyContent() throws Exception {
        PageResult<User> empty = new PageResult<>(List.of(), 137L, 7, 999);
        when(userService.getPage(999, 20)).thenReturn(empty);

        mockMvc.perform(get("/users?page=999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalPages").value(7));
    }
}
