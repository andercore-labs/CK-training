package com.andercore.usermgmt.controller;

import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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
    void getAllUsers_defaultParams_returnsPaginatedResponse() throws Exception {
        User user = new User();
        user.setEmail("bob@example.com");
        user.setFullName("Bob");
        user.setStatus("ACTIVE");

        var page = new PageImpl<>(List.of(user), PageRequest.of(0, 20), 1);
        when(userService.getAllUsers(PageRequest.of(0, 20))).thenReturn(page);

        mockMvc.perform(get("/users?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("bob@example.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.currentPage").value(0));
    }

    @Test
    void getAllUsers_sizeTooLarge_returns400() throws Exception {
        mockMvc.perform(get("/users?size=101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsers_beyondLastPage_returnsEmptyContent() throws Exception {
        var emptyPage = new PageImpl<User>(List.of(), PageRequest.of(999, 20), 0);
        when(userService.getAllUsers(PageRequest.of(999, 20))).thenReturn(emptyPage);

        mockMvc.perform(get("/users?page=999&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }
}
