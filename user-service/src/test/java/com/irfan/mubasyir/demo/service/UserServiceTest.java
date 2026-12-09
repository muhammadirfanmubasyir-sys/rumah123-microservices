package com.irfan.mubasyir.demo.service;

import com.irfan.mubasyir.demo.dto.CreateUserResponse;
import com.irfan.mubasyir.demo.dto.UserDto;
import com.irfan.mubasyir.demo.dto.UserRequest;
import com.irfan.mubasyir.demo.model.User;
import com.irfan.mubasyir.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Order Service Unit Tests")
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserRequest userRequest;
    private User savedUser;
    private UserDto userDto;
    private CreateUserResponse expectedResponse;

    @BeforeEach
    void setUp() {
        String userName = "Muhammad Irfan Mubasyir";
        int saikiInMS = 1796802151;

        userRequest = UserRequest.builder()
                .name(userName)
                .build();

        savedUser = User.builder()
                .id(1)
                .name(userName)
                .createdAt(saikiInMS)
                .updatedAt(saikiInMS)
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
    @DisplayName("Should successfully create a new user")
    void testCreateUserSuccess() {
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        CreateUserResponse response = userService.createUser(userRequest);

        assertNotNull(response);
        assertEquals(expectedResponse.isResult(), response.isResult());
        assertEquals(expectedResponse.getUser().getId(), response.getUser().getId());
        assertEquals(expectedResponse.getUser().getName(), response.getUser().getName());
        assertEquals(expectedResponse.getUser().getCreatedAt(), response.getUser().getCreatedAt());
        assertEquals(expectedResponse.getUser().getUpdatedAt(), response.getUser().getUpdatedAt());

        verify(userRepository).save(any(User.class));
        verifyNoMoreInteractions(userRepository);
    }
}
