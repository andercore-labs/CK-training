package com.andercore.usermgmt.controller;

import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.service.UserService;
import com.andercore.usermgmt.service.UserService.PageResult;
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
        when(userService.getUserById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void getUsers_defaultParams_returnsPaginatedResponse() throws Exception {
        User user = new User();
        user.setEmail("bob@example.com");
        PageResult<User> page = new PageResult<>(List.of(user), 1L, 1, 0);
        when(userService.getPage(0, 20)).thenReturn(page);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("bob@example.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.currentPage").value(0));
    }

    @Test
    void getUsers_sizeExceedsMax_returns400() throws Exception {
        when(userService.getPage(0, 101))
                .thenThrow(new IllegalArgumentException("size must not exceed 100"));

        mockMvc.perform(get("/users?size=101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("size must not exceed 100"));
    }

    @Test
    void getUsers_emptyPage_returnsEmptyContentList() throws Exception {
        PageResult<User> empty = new PageResult<>(List.of(), 0L, 0, 0);
        when(userService.getPage(0, 20)).thenReturn(empty);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }
}
