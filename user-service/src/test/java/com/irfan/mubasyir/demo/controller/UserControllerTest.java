package com.irfan.mubasyir.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irfan.mubasyir.demo.dto.CreateUserResponse;
import com.irfan.mubasyir.demo.dto.UserDto;
import com.irfan.mubasyir.demo.dto.UserRequest;
import com.irfan.mubasyir.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Controller Unit Tests")
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private ObjectMapper objectMapper;
    private UserRequest userRequest;
    private UserDto userDto;
    private CreateUserResponse expectedResponse;

    private String userName = "Muhammad Irfan Mubasyir";
    private Integer saikiInMS = 1796802151;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();

        userRequest = UserRequest.builder()
                .name(userName)
                .build();

        userDto = UserDto.builder()
                .id(1)
                .name(userName)
                .createdAt(saikiInMS)
                .updatedAt(saikiInMS)
                .build();

        expectedResponse = CreateUserResponse.builder()
                .result(true)
                .user(userDto)
                .build();
    }

    @Test
    @DisplayName("Should create user and return HTTP 201")
    void testCreateUserSuccess() throws Exception {
        when(userService.createUser(any(UserRequest.class)))
                .thenReturn(expectedResponse);

        String jsonRequest = objectMapper.writeValueAsString(userRequest);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                        .param("name", userName))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.id", is(1)))
                .andExpect(jsonPath("$.user.name", is(userName)))
                .andExpect(jsonPath("$.user.created_at", is(saikiInMS)))
                .andExpect(jsonPath("$.user.updated_at", is(saikiInMS)))
                .andDo(print());

        verify(userService).createUser(any(UserRequest.class));
    }
}
