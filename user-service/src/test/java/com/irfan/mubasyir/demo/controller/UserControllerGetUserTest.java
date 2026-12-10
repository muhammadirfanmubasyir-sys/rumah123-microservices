package com.irfan.mubasyir.demo.controller;

import com.irfan.mubasyir.demo.dto.GetAllUserResponse;
import com.irfan.mubasyir.demo.dto.GetUserResponse;
import com.irfan.mubasyir.demo.dto.UserDto;
import com.irfan.mubasyir.demo.exception.GlobalExceptionHandler;
import com.irfan.mubasyir.demo.exception.UserNotFoundException;
import com.irfan.mubasyir.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Controller getAllUsers and getUserById Unit Tests")
public class UserControllerGetUserTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private UserDto buildUserDto(Integer id, String name) {
        return UserDto.builder()
                .id(id)
                .name(name)
                .createdAt(1700000000)
                .updatedAt(1700000100)
                .build();
    }

    @Test
    @DisplayName("Should get users with default pagination params")
    void testGetAllUsersWithDefaultParams() throws Exception {
        GetAllUserResponse response = GetAllUserResponse.builder()
                .result(true)
                .users(List.of(buildUserDto(1, "Muhammad Irfan Mubasyir")))
                .build();
        when(userService.getAllUsers(1, 10)).thenReturn(response);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.users.length()", is(1)))
                .andExpect(jsonPath("$.users[0].id", is(1)))
                .andExpect(jsonPath("$.users[0].name", is("Muhammad Irfan Mubasyir")))
                .andExpect(jsonPath("$.users[0].created_at", is(1700000000)))
                .andExpect(jsonPath("$.users[0].updated_at", is(1700000100)))
                .andDo(print());

        verify(userService).getAllUsers(1, 10);
    }

    @Test
    @DisplayName("Should pass pagination params to the service")
    void testGetAllUsersWithCustomParams() throws Exception {
        GetAllUserResponse response = GetAllUserResponse.builder()
                .result(true)
                .users(List.of(buildUserDto(2, "Lorel Ipsum")))
                .build();
        when(userService.getAllUsers(3, 2)).thenReturn(response);

        mockMvc.perform(get("/users")
                        .param("page_num", "3")
                        .param("page_size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.users[0].id", is(2)))
                .andDo(print());

        verify(userService).getAllUsers(3, 2);
    }

    @Test
    @DisplayName("Should get a user by id")
    void testGetUserByIdSuccess() throws Exception {
        GetUserResponse response = GetUserResponse.builder()
                .result(true)
                .user(buildUserDto(5, "Lorel Ipsum"))
                .build();
        when(userService.getUserById("5")).thenReturn(response);

        mockMvc.perform(get("/users/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.user.id", is(5)))
                .andExpect(jsonPath("$.user.name", is("Lorel Ipsum")))
                .andExpect(jsonPath("$.user.created_at", is(1700000000)))
                .andExpect(jsonPath("$.user.updated_at", is(1700000100)))
                .andDo(print());

        verify(userService).getUserById("5");
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when user is not found")
    void testGetUserByIdNotFound() throws Exception {
        when(userService.getUserById("999")).thenThrow(new UserNotFoundException("999"));

        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.title", is("User Not Found")))
                .andExpect(jsonPath("$.detail", is("User not found with ID: 999")))
                .andDo(print());

        verify(userService).getUserById("999");
    }
}
