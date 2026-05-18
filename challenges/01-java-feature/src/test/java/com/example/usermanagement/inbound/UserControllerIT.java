package com.example.usermanagement.inbound;

import com.example.usermanagement.UserMother;
import com.example.usermanagement.application.PagedResponse;
import com.example.usermanagement.application.UserService;
import com.example.usermanagement.domain.UserId;
import com.example.usermanagement.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private UserMapper userMapper;

    @Test
    @DisplayName("given no params when GET /users then returns 200 with paginated envelope")
    void shouldReturnPaginatedResponse_whenDefaultParams() throws Exception {
        // Given
        var alice = UserMother.alice();
        var aliceDto = UserMother.aliceDto();
        when(userService.getUsers(0, 20)).thenReturn(UserMother.singlePageOf(alice));
        when(userMapper.toDto(alice)).thenReturn(aliceDto);

        // When / Then
        mockMvc.perform(get("/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].email").value("alice@example.com"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.totalPages").value(1))
            .andExpect(jsonPath("$.currentPage").value(0));

        verify(userService, times(1)).getUsers(0, 20);
    }

    @Test
    @DisplayName("given custom page and size when GET /users then delegates to service with those values")
    void shouldReturnPaginatedResponse_whenCustomPageAndSize() throws Exception {
        // Given
        var alice = UserMother.alice();
        var aliceDto = UserMother.aliceDto();
        var page = new PagedResponse<>(List.of(alice), 21L, 3, 1);
        when(userService.getUsers(1, 10)).thenReturn(page);
        when(userMapper.toDto(alice)).thenReturn(aliceDto);

        // When / Then
        mockMvc.perform(get("/users").param("page", "1").param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentPage").value(1))
            .andExpect(jsonPath("$.totalElements").value(21));

        verify(userService, times(1)).getUsers(1, 10);
    }

    @Test
    @DisplayName("given size=101 when GET /users then returns 400 before hitting service")
    void shouldReturn400_whenSizeExceedsMax() throws Exception {
        // When / Then
        mockMvc.perform(get("/users").param("size", "101"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("size must be <= 100"));

        verify(userService, never()).getUsers(anyInt(), anyInt());
    }

    @Test
    @DisplayName("given size=100 when GET /users then returns 200 at boundary")
    void shouldReturn200_whenSizeEqualsMax() throws Exception {
        // Given
        when(userService.getUsers(0, 100)).thenReturn(UserMother.emptyPage());

        // When / Then
        mockMvc.perform(get("/users").param("size", "100"))
            .andExpect(status().isOk());

        verify(userService, times(1)).getUsers(0, 100);
    }

    @Test
    @DisplayName("given valid id when GET /users/{id} then returns 200 with user")
    void shouldReturnUser_whenValidId() throws Exception {
        // Given
        var alice = UserMother.alice();
        var aliceDto = UserMother.aliceDto();
        when(userService.getUser(UserMother.ALICE_ID)).thenReturn(alice);
        when(userMapper.toDto(alice)).thenReturn(aliceDto);

        // When / Then
        mockMvc.perform(get("/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.email").value("alice@example.com"));

        verify(userService, times(1)).getUser(UserMother.ALICE_ID);
    }

    @Test
    @DisplayName("given unknown id when GET /users/{id} then returns 404")
    void shouldReturn404_whenUserNotFound() throws Exception {
        // Given
        var missingId = new UserId(99L);
        when(userService.getUser(missingId)).thenThrow(new UserNotFoundException(missingId));

        // When / Then
        mockMvc.perform(get("/users/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("The requested user does not exist."));

        verify(userService, times(1)).getUser(missingId);
    }
}
